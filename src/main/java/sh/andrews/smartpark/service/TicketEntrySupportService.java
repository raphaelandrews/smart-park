package sh.andrews.smartpark.service;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import sh.andrews.smartpark.exception.BusinessRuleException;
import sh.andrews.smartpark.exception.ConflictException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.ParkingSpaceModel;
import sh.andrews.smartpark.model.ParkingSpaceTypeModel;
import sh.andrews.smartpark.model.TariffModel;
import sh.andrews.smartpark.model.VehicleModel;
import sh.andrews.smartpark.repository.ParkingSpaceRepository;
import sh.andrews.smartpark.repository.ParkingSpaceTypeRepository;
import sh.andrews.smartpark.repository.TariffRepository;
import sh.andrews.smartpark.repository.TicketRepository;
import sh.andrews.smartpark.repository.VehicleRepository;

@Service
public class TicketEntrySupportService {

    private final VehicleRepository vehicleRepository;
    private final TariffRepository tariffRepository;
    private final ParkingSpaceRepository parkingSpaceRepository;
    private final ParkingSpaceTypeRepository parkingSpaceTypeRepository;
    private final TicketRepository ticketRepository;
    private final Clock clock;

    public TicketEntrySupportService(VehicleRepository vehicleRepository,
            TariffRepository tariffRepository,
            ParkingSpaceRepository parkingSpaceRepository,
            ParkingSpaceTypeRepository parkingSpaceTypeRepository,
            TicketRepository ticketRepository,
            Clock clock) {
        this.vehicleRepository = vehicleRepository;
        this.tariffRepository = tariffRepository;
        this.parkingSpaceRepository = parkingSpaceRepository;
        this.parkingSpaceTypeRepository = parkingSpaceTypeRepository;
        this.ticketRepository = ticketRepository;
        this.clock = clock;
    }

    public LocalDateTime now() {
        return LocalDateTime.now(clock).withNano(0);
    }

    public VehicleModel lockActiveVehicle(Integer id) {
        return vehicleRepository.findActiveForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Veículo " + id + " não encontrado."));
    }

    public TariffModel lockActiveTariff(Integer id) {
        return tariffRepository.findActiveForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tarifa " + id + " não encontrada."));
    }

    public TariffModel findActiveTariff(Integer id) {
        return tariffRepository.findByTariffIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tarifa " + id + " não encontrada."));
    }

    public ParkingSpaceTypeModel lockActiveType(Integer id) {
        return parkingSpaceTypeRepository.findActiveForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tipo de vaga " + id + " não encontrado ou inativo."));
    }

    public ParkingSpaceTypeModel findActiveType(Integer id) {
        return parkingSpaceTypeRepository.findByParkingSpaceTypeIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tipo de vaga " + id + " não encontrado ou inativo."));
    }

    public ParkingSpaceModel lockActiveSpaceForAssignment(Integer id) {
        ParkingSpaceModel space = parkingSpaceRepository.findByParkingSpaceIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vaga " + id + " não encontrada."));

        ParkingSpaceTypeModel type = lockActiveType(space.getType().getParkingSpaceTypeId());

        ParkingSpaceModel lockedSpace = parkingSpaceRepository.findActiveForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vaga " + id + " não encontrada."));

        if (!lockedSpace.getType().getParkingSpaceTypeId().equals(type.getParkingSpaceTypeId())) {
            throw new BusinessRuleException("O tipo da vaga " + lockedSpace.getCode() + " foi alterado.");
        }
        return lockedSpace;
    }

    public void validateTimeSequence(LocalDateTime entryTime, LocalDateTime exitTime) {
        if (exitTime != null && exitTime.isBefore(entryTime)) {
            throw new BusinessRuleException(
                    "A saída do ticket não pode ser anterior à entrada.");
        }
    }

    public boolean isOpen(Boolean active, LocalDateTime exitTime) {
        return Boolean.TRUE.equals(active) && exitTime == null;
    }

    public void checkVehicleHasNoOpenTicket(VehicleModel vehicle, Integer ignoreTicketId, boolean conflict) {
        boolean hasOpenTicket;
        if (ignoreTicketId == null) {
            hasOpenTicket = ticketRepository
                    .existsByVehicle_VehicleIdAndExitTimeIsNullAndActiveTrue(vehicle.getVehicleId());
        } else {
            hasOpenTicket = ticketRepository
                    .existsByVehicle_VehicleIdAndExitTimeIsNullAndActiveTrueAndTicketIdNot(
                            vehicle.getVehicleId(), ignoreTicketId);
        }

        if (hasOpenTicket) {
            String message = "O veículo " + vehicle.getLicensePlate()
                    + " já possui outro ticket aberto.";
            if (conflict) {
                throw new ConflictException(message);
            }
            throw new BusinessRuleException(message);
        }
    }

    public void checkSpaceAvailableForOpenTicket(ParkingSpaceModel space, Integer ignoreTicketId,
            boolean conflict) {
        if (Boolean.TRUE.equals(space.getBlocked())) {
            throw new BusinessRuleException(
                    "A vaga " + space.getCode() + " está bloqueada.");
        }

        boolean occupied;
        if (ignoreTicketId == null) {
            occupied = ticketRepository
                    .existsByParkingSpace_ParkingSpaceIdAndExitTimeIsNullAndActiveTrue(
                            space.getParkingSpaceId());
        } else {
            occupied = ticketRepository
                    .existsByParkingSpace_ParkingSpaceIdAndExitTimeIsNullAndActiveTrueAndTicketIdNot(
                            space.getParkingSpaceId(), ignoreTicketId);
        }

        if (occupied) {
            String message = "A vaga " + space.getCode()
                    + " já está ocupada por outro ticket aberto.";
            if (conflict) {
                throw new ConflictException(message);
            }
            throw new BusinessRuleException(message);
        }
    }
}
