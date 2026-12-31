package sh.andrews.smartpark.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.TicketRequestDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.ParkingSpaceModel;
import sh.andrews.smartpark.model.TariffModel;
import sh.andrews.smartpark.model.TicketModel;
import sh.andrews.smartpark.model.VehicleModel;
import sh.andrews.smartpark.repository.TicketRepository;
import sh.andrews.smartpark.service.TicketEntrySupportService;
import sh.andrews.smartpark.service.TicketService;

@Service
public class UC14Service {

    private final TicketService ticketService;
    private final TicketRepository ticketRepository;
    private final TicketEntrySupportService support;

    public UC14Service(TicketService ticketService,
            TicketRepository ticketRepository,
            TicketEntrySupportService support) {
        this.ticketService = ticketService;
        this.ticketRepository = ticketRepository;
        this.support = support;
    }

    @Transactional
    public TicketResponseDTO createTicket(TicketRequestDTO request) {
        if (request.getVeiculoID() == null || request.getTarifaID() == null) {
            throw new InvalidRequestException("O veículo e a tarifa são obrigatórios.");
        }

        VehicleModel vehicle = support.lockActiveVehicle(request.getVeiculoID());
        support.lockActiveTariff(request.getTarifaID());
        ParkingSpaceModel space = request.getVagaID() == null
                ? null
                : support.lockActiveSpaceForAssignment(request.getVagaID());

        LocalDateTime entryTime = request.getDataHoraEntrada() == null
                ? support.now()
                : request.getDataHoraEntrada();
        request.setDataHoraEntrada(entryTime);
        LocalDateTime exitTime = request.getDataHoraSaida();
        Boolean active = request.getAtivo() == null ? true : request.getAtivo();

        support.validateTimeSequence(entryTime, exitTime);

        if (support.isOpen(active, exitTime)) {
            support.checkVehicleHasNoOpenTicket(vehicle, null, false);
            if (space != null) {
                support.checkSpaceAvailableForOpenTicket(space, null, false);
            }
        }

        return ticketService.register(request);
    }

    @Transactional
    public TicketResponseDTO updateTicket(Integer id, TicketRequestDTO request) {
        TicketModel ticket = ticketRepository.findByTicketIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket " + id + " não encontrado."));

        VehicleModel vehicle = ticket.getVehicle();
        if (request.getVeiculoID() != null) {
            vehicle = support.lockActiveVehicle(request.getVeiculoID());
        }

        TariffModel tariff = ticket.getTariff();
        if (request.getTarifaID() != null) {
            tariff = support.lockActiveTariff(request.getTarifaID());
        }

        ParkingSpaceModel space = ticket.getParkingSpace();
        if (request.getVagaID() != null) {
            space = support.lockActiveSpaceForAssignment(request.getVagaID());
        }

        LocalDateTime entryTime = request.getDataHoraEntrada() == null
                ? ticket.getEntryTime()
                : request.getDataHoraEntrada();
        LocalDateTime exitTime = request.getDataHoraSaida();
        Boolean active = request.getAtivo() == null ? ticket.getActive() : request.getAtivo();

        support.validateTimeSequence(entryTime, exitTime);

        if (support.isOpen(active, exitTime)) {
            support.checkVehicleHasNoOpenTicket(vehicle, id, false);
            if (space != null) {
                support.checkSpaceAvailableForOpenTicket(space, id, false);
            }
        }

        return ticketService.update(id, request);
    }
}
