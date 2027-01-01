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
    public TicketResponseDTO registerEntry(TicketEntryRequestDTO request) {
        VehicleModel vehicle = support.lockActiveVehicle(request.getVehicleId());
        support.lockActiveTariff(request.getTariffId());
        ParkingSpaceModel space = support.lockActiveSpaceForAssignment(request.getParkingSpaceId());

        support.checkVehicleHasNoOpenTicket(vehicle, null, true);
        support.checkSpaceAvailableForOpenTicket(space, null, true);

        TicketRequestDTO ticketRequest = new TicketRequestDTO();
        ticketRequest.setVehicleId(request.getVehicleId());
        ticketRequest.setParkingSpaceId(request.getParkingSpaceId());
        ticketRequest.setTariffId(request.getTariffId());
        ticketRequest.setEntryTime(request.getEntryTime() == null
                ? support.now()
                : request.getEntryTime());
        ticketRequest.setActive(true);

        return ticketService.register(ticketRequest);
    }
}
