package sh.andrews.smartpark.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.AutomaticEntryRequestDTO;
import sh.andrews.smartpark.dto.request.TicketRequestDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.exception.BusinessRuleException;
import sh.andrews.smartpark.exception.ConflictException;
import sh.andrews.smartpark.model.ParkingSpaceModel;
import sh.andrews.smartpark.model.ParkingSpaceTypeModel;
import sh.andrews.smartpark.model.VehicleModel;
import sh.andrews.smartpark.repository.ParkingSpaceRepository;
import sh.andrews.smartpark.repository.TicketRepository;
import sh.andrews.smartpark.service.TicketEntrySupportService;
import sh.andrews.smartpark.service.TicketService;

@Service
public class UC28Service {

    private final TicketService ticketService;
    private final TicketEntrySupportService support;
    private final ParkingSpaceRepository parkingSpaceRepository;
    private final TicketRepository ticketRepository;

    public UC28Service(TicketService ticketService,
            TicketEntrySupportService support,
            ParkingSpaceRepository parkingSpaceRepository,
            TicketRepository ticketRepository) {
        this.ticketService = ticketService;
        this.support = support;
        this.parkingSpaceRepository = parkingSpaceRepository;
        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public TicketResponseDTO entradaAutomatica(AutomaticEntryRequestDTO request) {
        VehicleModel vehicle = support.lockActiveVehicle(request.getVeiculoID());
        support.lockActiveTariff(request.getTarifaID());
        ParkingSpaceTypeModel type = support.lockActiveType(request.getTipoVagaID());

        if (Boolean.TRUE.equals(type.getRequiresCredential())
                && !Boolean.TRUE.equals(request.getCredencialApresentada())) {
            throw new BusinessRuleException(
                    "Este tipo de vaga exige a apresentação de credencial.");
        }

        support.checkVehicleHasNoOpenTicket(vehicle, null, false);

        List<ParkingSpaceModel> spaces = parkingSpaceRepository
                .findByTypeAndActiveTrueOrderByCodeAscParkingSpaceIdAsc(type);

        ParkingSpaceModel selected = null;
        for (ParkingSpaceModel space : spaces) {
            if (Boolean.TRUE.equals(space.getBlocked())) {
                continue;
            }
            if (ticketRepository
                    .existsByParkingSpace_ParkingSpaceIdAndExitTimeIsNullAndActiveTrue(
                            space.getParkingSpaceId())) {
                continue;
            }
            selected = space;
            break;
        }

        if (selected == null) {
            throw new ConflictException(
                    "Não há vaga disponível para o tipo informado.");
        }

        ParkingSpaceModel lockedSpace = support
                .lockActiveSpaceForAssignment(selected.getParkingSpaceId());

        TicketRequestDTO ticketRequest = new TicketRequestDTO();
        ticketRequest.setVeiculoID(request.getVeiculoID());
        ticketRequest.setVagaID(lockedSpace.getParkingSpaceId());
        ticketRequest.setTarifaID(request.getTarifaID());
        ticketRequest.setDataHoraEntrada(request.getDataHoraEntrada() == null
                ? support.now()
                : request.getDataHoraEntrada());
        ticketRequest.setAtivo(true);

        return ticketService.register(ticketRequest);
    }
}
