package sh.andrews.smartpark.service;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import sh.andrews.smartpark.repository.ParkingSpaceRepository;
import sh.andrews.smartpark.repository.TariffRepository;
import sh.andrews.smartpark.repository.TicketRepository;
import sh.andrews.smartpark.repository.VehicleRepository;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingSpaceRepository parkingSpaceRepository;
    private final TariffRepository tariffRepository;
    private final Clock clock;

    public TicketService(TicketRepository ticketRepository,
            VehicleRepository vehicleRepository,
            ParkingSpaceRepository parkingSpaceRepository,
            TariffRepository tariffRepository,
            Clock clock) {
        this.ticketRepository = ticketRepository;
        this.vehicleRepository = vehicleRepository;
        this.parkingSpaceRepository = parkingSpaceRepository;
        this.tariffRepository = tariffRepository;
        this.clock = clock;
    }

    @Transactional
    public TicketResponseDTO register(TicketRequestDTO request) {
        if (request.getVehicleId() == null || request.getTariffId() == null) {
            throw new InvalidRequestException("O veículo e a tarifa são obrigatórios.");
        }

        VehicleModel vehicle = findActiveVehicle(request.getVehicleId());
        TariffModel tariff = findActiveTariff(request.getTariffId());
        ParkingSpaceModel space = request.getParkingSpaceId() == null
                ? null
                : findActiveSpace(request.getParkingSpaceId());

        if (request.getEntryTime() == null) {
            request.setEntryTime(LocalDateTime.now(clock).withNano(0));
        }

        TicketModel saved = ticketRepository.save(request.toEntity(vehicle, space, tariff));
        return TicketResponseDTO.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public TicketResponseDTO findById(Integer id) {
        return TicketResponseDTO.fromEntity(findActiveEntity(id));
    }

    @Transactional(readOnly = true)
    public Page<TicketResponseDTO> findAll(Pageable pageable) {
        return ticketRepository.findByActiveTrue(pageable)
                .map(TicketResponseDTO::fromEntity);
    }

    @Transactional
    public TicketResponseDTO update(Integer id, TicketRequestDTO request) {
        TicketModel ticket = findActiveEntity(id);

        VehicleModel vehicle = ticket.getVehicle();
        if (request.getVehicleId() != null) {
            vehicle = findActiveVehicle(request.getVehicleId());
        }

        TariffModel tariff = ticket.getTariff();
        if (request.getTariffId() != null) {
            tariff = findActiveTariff(request.getTariffId());
        }

        ParkingSpaceModel space = ticket.getParkingSpace();
        if (request.getParkingSpaceId() != null) {
            space = findActiveSpace(request.getParkingSpaceId());
        }

        if (request.getEntryTime() != null) {
            ticket.setEntryTime(request.getEntryTime());
        }

        ticket.setVehicle(vehicle);
        ticket.setTariff(tariff);
        ticket.setParkingSpace(space);
        ticket.setExitTime(request.getExitTime());
        if (request.getActive() != null) {
            ticket.setActive(request.getActive());
        }

        return TicketResponseDTO.fromEntity(ticketRepository.save(ticket));
    }

    @Transactional
    public void deactivate(Integer id) {
        TicketModel ticket = findActiveEntity(id);
        ticket.setActive(false);
    }

    private TicketModel findActiveEntity(Integer id) {
        return ticketRepository.findByTicketIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket " + id + " não encontrado."));
    }

    private VehicleModel findActiveVehicle(Integer id) {
        return vehicleRepository.findByVehicleIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Veículo " + id + " não encontrado."));
    }

    private TariffModel findActiveTariff(Integer id) {
        return tariffRepository.findByTariffIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tarifa " + id + " não encontrada."));
    }

    private ParkingSpaceModel findActiveSpace(Integer id) {
        return parkingSpaceRepository.findByParkingSpaceIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vaga " + id + " não encontrada."));
    }
}
