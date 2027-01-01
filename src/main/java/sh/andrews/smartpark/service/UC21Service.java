package sh.andrews.smartpark.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.TicketRequestDTO;
import sh.andrews.smartpark.dto.response.ContractedPriceResponseDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.ContractedPriceModel;
import sh.andrews.smartpark.model.ParkingSpaceModel;
import sh.andrews.smartpark.model.TariffModel;
import sh.andrews.smartpark.model.VehicleModel;
import sh.andrews.smartpark.repository.ContractedPriceRepository;
import sh.andrews.smartpark.repository.TicketRepository;
import sh.andrews.smartpark.service.TicketEntrySupportService;
import sh.andrews.smartpark.service.TicketService;

@Service
public class UC21Service {

    private final TicketService ticketService;
    private final TicketRepository ticketRepository;
    private final ContractedPriceRepository contractedPriceRepository;
    private final TicketEntrySupportService support;

    public UC21Service(TicketService ticketService,
            TicketRepository ticketRepository,
            ContractedPriceRepository contractedPriceRepository,
            TicketEntrySupportService support) {
        this.ticketService = ticketService;
        this.ticketRepository = ticketRepository;
        this.contractedPriceRepository = contractedPriceRepository;
        this.support = support;
    }

    @Transactional
    public TicketResponseDTO createTicket(TicketRequestDTO request) {
        if (request.getVehicleId() == null || request.getTariffId() == null) {
            throw new InvalidRequestException("O veículo e a tarifa são obrigatórios.");
        }

        VehicleModel vehicle = support.lockActiveVehicle(request.getVehicleId());
        TariffModel tariff = support.lockActiveTariff(request.getTariffId());
        ParkingSpaceModel space = request.getParkingSpaceId() == null
                ? null
                : support.lockActiveSpaceForAssignment(request.getParkingSpaceId());

        LocalDateTime entryTime = request.getEntryTime() == null
                ? support.now()
                : request.getEntryTime();
        request.setEntryTime(entryTime);
        LocalDateTime exitTime = request.getExitTime();
        Boolean active = request.getActive() == null ? true : request.getActive();

        support.validateTimeSequence(entryTime, exitTime);

        if (support.isOpen(active, exitTime)) {
            support.checkVehicleHasNoOpenTicket(vehicle, null, false);
            if (space != null) {
                support.checkSpaceAvailableForOpenTicket(space, null, false);
            }
        }

        TicketResponseDTO created = ticketService.register(request);

        ContractedPriceModel price = new ContractedPriceModel(created.getTicketId(),
                tariff.getFirstHourRate(), tariff.getAdditionalHourRate(),
                tariff.getToleranceMinutes());
        contractedPriceRepository.save(price);

        return created;
    }

    @Transactional(readOnly = true)
    public ContractedPriceResponseDTO findContractedPrice(Integer id) {
        ticketRepository.findByTicketIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket " + id + " não encontrado."));

        ContractedPriceModel price = contractedPriceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Preço contratado não encontrado para o ticket " + id + "."));

        return ContractedPriceResponseDTO.fromEntity(price);
    }
}
