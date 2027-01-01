package sh.andrews.smartpark.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.TicketPriceSimulationResponseDTO;
import sh.andrews.smartpark.exception.BusinessRuleException;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.ContractedPriceModel;
import sh.andrews.smartpark.model.TicketModel;
import sh.andrews.smartpark.repository.ContractedPriceRepository;
import sh.andrews.smartpark.repository.TicketRepository;

@Service
public class UC17Service {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final TicketRepository ticketRepository;
    private final ContractedPriceRepository contractedPriceRepository;

    public UC17Service(TicketRepository ticketRepository,
            ContractedPriceRepository contractedPriceRepository) {
        this.ticketRepository = ticketRepository;
        this.contractedPriceRepository = contractedPriceRepository;
    }

    @Transactional(readOnly = true)
    public TicketPriceSimulationResponseDTO simulate(Integer id, String exitTimeText) {
        LocalDateTime exitTime;
        try {
            exitTime = LocalDateTime.parse(exitTimeText, FORMATTER);
        } catch (DateTimeParseException ex) {
            throw new InvalidRequestException(
                    "Data/hora inválida. Use o formato yyyy-MM-ddTHH:mm:ss.");
        }

        TicketModel ticket = ticketRepository.findByTicketIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket " + id + " não encontrado."));

        return calculateFor(ticket, exitTime);
    }

    public TicketPriceSimulationResponseDTO calculateFor(TicketModel ticket,
            LocalDateTime exitTime) {
        if (exitTime.isBefore(ticket.getEntryTime())) {
            throw new BusinessRuleException(
                    "A saída do ticket não pode ser anterior à entrada.");
        }

        long durationSeconds = Duration.between(ticket.getEntryTime(), exitTime).getSeconds();

        ContractedPriceModel contractedPrice = contractedPriceRepository
                .findById(ticket.getTicketId())
                .orElse(null);

        BigDecimal firstHourRate;
        BigDecimal additionalHourRate;
        Short toleranceMinutes;

        if (contractedPrice != null) {
            firstHourRate = contractedPrice.getFirstHourRate();
            additionalHourRate = contractedPrice.getAdditionalHourRate();
            toleranceMinutes = contractedPrice.getToleranceMinutes();
        } else {
            firstHourRate = ticket.getTariff().getFirstHourRate();
            additionalHourRate = ticket.getTariff().getAdditionalHourRate();
            toleranceMinutes = ticket.getTariff().getToleranceMinutes();
        }

        long toleranceSeconds = (toleranceMinutes == null ? 0 : toleranceMinutes) * 60L;
        long additionalHours = durationSeconds > 3600
                ? (durationSeconds - 3600 + 3599) / 3600
                : 0;

        BigDecimal amount;
        if (durationSeconds <= toleranceSeconds) {
            amount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        } else {
            amount = firstHourRate.add(
                    additionalHourRate.multiply(BigDecimal.valueOf(additionalHours)))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        return new TicketPriceSimulationResponseDTO(ticket.getTicketId(), exitTime,
                durationSeconds, additionalHours, amount);
    }
}
