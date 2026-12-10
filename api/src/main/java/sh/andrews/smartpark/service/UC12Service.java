package sh.andrews.smartpark.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.PaymentRequestDTO;
import sh.andrews.smartpark.dto.request.TicketRequestDTO;
import sh.andrews.smartpark.dto.response.PaymentResponseDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.exception.BusinessRuleException;
import sh.andrews.smartpark.exception.DuplicateResourceException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.entity.ParkingSpace;
import sh.andrews.smartpark.model.entity.Payment;
import sh.andrews.smartpark.model.entity.Tariff;
import sh.andrews.smartpark.model.entity.Ticket;
import sh.andrews.smartpark.model.entity.Vehicle;
import sh.andrews.smartpark.repository.ParkingSpaceRepository;
import sh.andrews.smartpark.repository.PaymentRepository;
import sh.andrews.smartpark.repository.TicketRepository;
import sh.andrews.smartpark.repository.VehicleRepository;

@Service
public class UC12Service {

  private final TicketService ticketService;
  private final PaymentService paymentService;
  private final TicketRepository ticketRepository;
  private final PaymentRepository paymentRepository;
  private final VehicleRepository vehicleRepository;
  private final ParkingSpaceRepository parkingSpaceRepository;
  private final TariffService tariffService;
  private final TicketPricingService pricingService;

  public UC12Service(TicketService ticketService,
      PaymentService paymentService,
      TicketRepository ticketRepository,
      PaymentRepository paymentRepository,
      VehicleRepository vehicleRepository,
      ParkingSpaceRepository parkingSpaceRepository,
      TariffService tariffService,
      TicketPricingService pricingService) {
    this.ticketService = ticketService;
    this.paymentService = paymentService;
    this.ticketRepository = ticketRepository;
    this.paymentRepository = paymentRepository;
    this.vehicleRepository = vehicleRepository;
    this.parkingSpaceRepository = parkingSpaceRepository;
    this.tariffService = tariffService;
    this.pricingService = pricingService;
  }

  @Transactional
  public TicketResponseDTO createTicket(TicketRequestDTO request) {
    if (request.getEntryTime() == null) {
      request.setEntryTime(LocalDateTime.now());
    }

    if (request.getExitTime() != null
        && request.getExitTime().isBefore(request.getEntryTime())) {
      throw new BusinessRuleException(
          "A saída do ticket não pode ser anterior à entrada.");
    }

    return ticketService.register(request);
  }

  @Transactional
  public TicketResponseDTO updateTicket(Long id, TicketRequestDTO request) {
    Ticket ticket = ticketRepository.findByIdAndActiveTrue(id)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Ticket " + id + " não encontrado."));

    Vehicle vehicle = ticket.getVehicle();
    if (request.getVehicleId() != null) {
      vehicle = vehicleRepository.findByIdAndActiveTrue(request.getVehicleId())
          .orElseThrow(() -> new ResourceNotFoundException(
              "Veículo " + request.getVehicleId() + " não encontrado."));
    }

    ParkingSpace space = ticket.getParkingSpace();
    if (request.getParkingSpaceId() != null) {
      space = parkingSpaceRepository.findByIdAndActiveTrue(request.getParkingSpaceId())
          .orElseThrow(() -> new ResourceNotFoundException(
              "Vaga " + request.getParkingSpaceId() + " não encontrada."));
    }

    Tariff tariff = tariffService.resolveForVehicleType(vehicle.getVehicleType());

    LocalDateTime entryTime = request.getEntryTime() == null
        ? ticket.getEntryTime()
        : request.getEntryTime();
    LocalDateTime exitTime = request.getExitTime();

    if (exitTime != null && exitTime.isBefore(entryTime)) {
      throw new BusinessRuleException(
          "A saída do ticket não pode ser anterior à entrada.");
    }

    Payment payment = paymentRepository.findByTicketIdAndActiveTrue(id).orElse(null);
    if (payment != null && payment.getPaymentDateTime().isBefore(entryTime)) {
      throw new BusinessRuleException(
          "O pagamento não pode ser anterior à entrada do ticket.");
    }
    if (payment != null && exitTime != null
        && payment.getPaymentDateTime().isAfter(exitTime)) {
      throw new BusinessRuleException(
          "O pagamento não pode ser posterior à saída do ticket.");
    }

    Boolean active = request.getActive() == null ? ticket.getActive() : request.getActive();
    boolean open = Boolean.TRUE.equals(active) && exitTime == null;

    if (open && ticketRepository
        .existsByVehicleIdAndExitTimeIsNullAndActiveTrueAndIdNot(vehicle.getId(), id)) {
      throw new BusinessRuleException(
          "O veículo " + vehicle.getLicensePlate() + " já possui outro ticket aberto.");
    }
    if (space != null && Boolean.TRUE.equals(space.getBlocked())) {
      throw new BusinessRuleException(
          "A vaga " + space.getCode() + " está bloqueada.");
    }
    if (space != null && ticketRepository
        .existsByParkingSpaceIdAndExitTimeIsNullAndActiveTrueAndIdNot(space.getId(), id)) {
      throw new BusinessRuleException(
          "A vaga " + space.getCode() + " já está ocupada por outro ticket aberto.");
    }

    ticket.setVehicle(vehicle);
    ticket.setParkingSpace(space);
    ticket.setTariff(tariff);
    ticket.setFirstHourRate(tariff.getFirstHourRate());
    ticket.setAdditionalHourRate(tariff.getAdditionalHourRate());
    ticket.setToleranceMinutes(tariff.getToleranceMinutes());
    ticket.setEntryTime(entryTime);
    ticket.setExitTime(exitTime);
    ticket.setActive(active);

    return TicketResponseDTO.fromEntity(ticketRepository.save(ticket));
  }

  @Transactional
  public PaymentResponseDTO createPayment(PaymentRequestDTO request) {
    Ticket ticket = ticketRepository.findByIdAndActiveTrue(request.getTicketId())
        .orElseThrow(() -> new ResourceNotFoundException(
            "Ticket " + request.getTicketId() + " não encontrado."));

    LocalDateTime paymentDateTime = request.getPaymentDateTime() == null
        ? LocalDateTime.now()
        : request.getPaymentDateTime();

    if (paymentDateTime.isBefore(ticket.getEntryTime())) {
      throw new BusinessRuleException(
          "O pagamento não pode ser anterior à entrada do ticket.");
    }
    if (ticket.getExitTime() != null && paymentDateTime.isAfter(ticket.getExitTime())) {
      throw new BusinessRuleException(
          "O pagamento não pode ser posterior à saída do ticket.");
    }

    if (ticket.getExitTime() == null) {
      ticket.setExitTime(paymentDateTime);
      ticketRepository.save(ticket);
    }

    request.setPaymentDateTime(paymentDateTime);
    return paymentService.register(request);
  }

  @Transactional
  public PaymentResponseDTO updatePayment(Long id, PaymentRequestDTO request) {
    Payment payment = paymentRepository.findByIdAndActiveTrue(id)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Pagamento " + id + " não encontrado."));

    Ticket ticket = payment.getTicket();
    if (request.getTicketId() != null) {
      ticket = ticketRepository.findByIdAndActiveTrue(request.getTicketId())
          .orElseThrow(() -> new ResourceNotFoundException(
              "Ticket " + request.getTicketId() + " não encontrado."));
    }

    LocalDateTime paymentDateTime = request.getPaymentDateTime() == null
        ? payment.getPaymentDateTime()
        : request.getPaymentDateTime();

    if (paymentDateTime.isBefore(ticket.getEntryTime())) {
      throw new BusinessRuleException(
          "O pagamento não pode ser anterior à entrada do ticket.");
    }
    if (ticket.getExitTime() != null && paymentDateTime.isAfter(ticket.getExitTime())) {
      throw new BusinessRuleException(
          "O pagamento não pode ser posterior à saída do ticket.");
    }

    if (!payment.getTicket().getId().equals(ticket.getId())
        && paymentRepository.existsByTicketId(ticket.getId())) {
      throw new DuplicateResourceException("pagamento", "ticket", ticket.getId());
    }

    if (!payment.getTicket().getId().equals(ticket.getId())) {
      payment.setAmount(pricingService.calculateAmount(ticket));
    }

    payment.setTicket(ticket);
    payment.setPaymentDateTime(paymentDateTime);
    return PaymentResponseDTO.fromEntity(paymentRepository.save(payment));
  }
}
