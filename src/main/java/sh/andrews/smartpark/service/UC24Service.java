package sh.andrews.smartpark.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.TicketEntryRequestDTO;
import sh.andrews.smartpark.dto.request.TicketRequestDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.model.ParkingSpaceModel;
import sh.andrews.smartpark.model.VehicleModel;
import sh.andrews.smartpark.service.TicketEntrySupportService;
import sh.andrews.smartpark.service.TicketService;

@Service
public class UC24Service {

    private final TicketService ticketService;
    private final TicketEntrySupportService support;

    public UC24Service(TicketService ticketService,
            TicketEntrySupportService support) {
        this.ticketService = ticketService;
        this.support = support;
    }

    @Transactional
    public TicketResponseDTO registrarEntrada(TicketEntryRequestDTO request) {
        VehicleModel vehicle = support.lockActiveVehicle(request.getVeiculoID());
        support.lockActiveTariff(request.getTarifaID());
        ParkingSpaceModel space = support.lockActiveSpaceForAssignment(request.getVagaID());

        support.checkVehicleHasNoOpenTicket(vehicle, null, true);
        support.checkSpaceAvailableForOpenTicket(space, null, true);

        TicketRequestDTO ticketRequest = new TicketRequestDTO();
        ticketRequest.setVeiculoID(request.getVeiculoID());
        ticketRequest.setVagaID(request.getVagaID());
        ticketRequest.setTarifaID(request.getTarifaID());
        ticketRequest.setDataHoraEntrada(request.getDataHoraEntrada() == null
                ? support.now()
                : request.getDataHoraEntrada());
        ticketRequest.setAtivo(true);

        return ticketService.register(ticketRequest);
    }
}
