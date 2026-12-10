package sh.andrews.smartpark.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.TicketRequestDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.exception.BusinessRuleException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.entity.ParkingSpace;
import sh.andrews.smartpark.model.entity.Tariff;
import sh.andrews.smartpark.model.entity.Ticket;
import sh.andrews.smartpark.model.entity.Vehicle;
import sh.andrews.smartpark.repository.ParkingSpaceRepository;
import sh.andrews.smartpark.repository.TicketRepository;
import sh.andrews.smartpark.repository.VehicleRepository;

@Service
public class UC14Service {

  private final TicketService ticketService;
  private final TicketRepository ticketRepository;
  private final VehicleRepository vehicleRepository;
  private final ParkingSpaceRepository parkingSpaceRepository;
  private final TariffService tariffService;

  public UC14Service(TicketService ticketService,
      TicketRepository ticketRepository,
      VehicleRepository vehicleRepository,
      ParkingSpaceRepository parkingSpaceRepository,
      TariffService tariffService) {
    this.ticketService = ticketService;
    this.ticketRepository = ticketRepository;
    this.vehicleRepository = vehicleRepository;
    this.parkingSpaceRepository = parkingSpaceRepository;
    this.tariffService = tariffService;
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
}
