package sh.andrews.smartpark.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.DeactivateParkingSpaceTypeRequestDTO;
import sh.andrews.smartpark.dto.response.DeactivateParkingSpaceTypeResponseDTO;
import sh.andrews.smartpark.exception.BusinessRuleException;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.model.ParkingSpaceModel;
import sh.andrews.smartpark.model.ParkingSpaceTypeModel;
import sh.andrews.smartpark.repository.ParkingSpaceRepository;
import sh.andrews.smartpark.repository.ParkingSpaceTypeRepository;
import sh.andrews.smartpark.repository.TicketRepository;
import sh.andrews.smartpark.service.TicketEntrySupportService;

@Service
public class UC29Service {

    private final TicketEntrySupportService support;
    private final ParkingSpaceRepository parkingSpaceRepository;
    private final ParkingSpaceTypeRepository parkingSpaceTypeRepository;
    private final TicketRepository ticketRepository;

    public UC29Service(TicketEntrySupportService support,
            ParkingSpaceRepository parkingSpaceRepository,
            ParkingSpaceTypeRepository parkingSpaceTypeRepository,
            TicketRepository ticketRepository) {
        this.support = support;
        this.parkingSpaceRepository = parkingSpaceRepository;
        this.parkingSpaceTypeRepository = parkingSpaceTypeRepository;
        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public DeactivateParkingSpaceTypeResponseDTO desativar(Integer id,
            DeactivateParkingSpaceTypeRequestDTO request) {
        if (!Boolean.TRUE.equals(request.getConfirmar())) {
            throw new InvalidRequestException(
                    "É necessário confirmar a desativação do tipo de vaga.");
        }

        ParkingSpaceTypeModel type = support.lockActiveType(id);
        List<ParkingSpaceModel> activeSpaces = parkingSpaceRepository
                .findByTypeAndActiveTrueOrderByCodeAscParkingSpaceIdAsc(type);

        for (ParkingSpaceModel space : activeSpaces) {
            if (ticketRepository
                    .existsByParkingSpace_ParkingSpaceIdAndExitTimeIsNullAndActiveTrue(
                            space.getParkingSpaceId())) {
                throw new BusinessRuleException(
                        "A vaga " + space.getCode()
                                + " está ocupada e impede a desativação do tipo.");
            }
        }

        long quantity = activeSpaces.size();
        for (ParkingSpaceModel space : activeSpaces) {
            space.setActive(false);
        }
        parkingSpaceRepository.saveAll(activeSpaces);

        type.setActive(false);
        parkingSpaceTypeRepository.save(type);
        return new DeactivateParkingSpaceTypeResponseDTO(
                type.getParkingSpaceTypeId(), quantity);
    }
}
