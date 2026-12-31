package sh.andrews.smartpark.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.ParkingSpaceAvailabilityResponseDTO;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.ParkingSpaceModel;
import sh.andrews.smartpark.model.ParkingSpaceTypeModel;
import sh.andrews.smartpark.repository.ParkingSpaceRepository;
import sh.andrews.smartpark.repository.ParkingSpaceTypeRepository;
import sh.andrews.smartpark.repository.TicketRepository;

@Service
public class UC19Service {

    private final ParkingSpaceTypeRepository typeRepository;
    private final ParkingSpaceRepository spaceRepository;
    private final TicketRepository ticketRepository;

    public UC19Service(ParkingSpaceTypeRepository typeRepository,
            ParkingSpaceRepository spaceRepository,
            TicketRepository ticketRepository) {
        this.typeRepository = typeRepository;
        this.spaceRepository = spaceRepository;
        this.ticketRepository = ticketRepository;
    }

    @Transactional(readOnly = true)
    public ParkingSpaceAvailabilityResponseDTO consultar(Integer id) {
        ParkingSpaceTypeModel type = typeRepository.findByParkingSpaceTypeIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tipo de vaga " + id + " não encontrado ou inativo."));

        List<ParkingSpaceModel> spaces = spaceRepository
                .findByTypeAndActiveTrueOrderByCodeAscParkingSpaceIdAsc(type);

        long total = spaces.size();
        long blocked = 0;
        long occupied = 0;
        long free = 0;

        for (ParkingSpaceModel space : spaces) {
            if (Boolean.TRUE.equals(space.getBlocked())) {
                blocked++;
            } else if (ticketRepository
                    .existsByParkingSpace_ParkingSpaceIdAndExitTimeIsNullAndActiveTrue(
                            space.getParkingSpaceId())) {
                occupied++;
            } else {
                free++;
            }
        }

        return new ParkingSpaceAvailabilityResponseDTO(type.getParkingSpaceTypeId(),
                total, blocked, occupied, free);
    }
}
