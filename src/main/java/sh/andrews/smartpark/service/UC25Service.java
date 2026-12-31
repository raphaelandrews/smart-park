package sh.andrews.smartpark.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.DailyPaymentItemDTO;
import sh.andrews.smartpark.dto.response.DailyPaymentSummaryResponseDTO;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.model.PaymentModel;
import sh.andrews.smartpark.repository.PaymentRepository;

@Service
public class UC25Service {

    private final PaymentRepository repository;

    public UC25Service(PaymentRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public DailyPaymentSummaryResponseDTO consultar(LocalDate dataInicial, LocalDate dataFinal) {
        if (dataInicial.isAfter(dataFinal)) {
            throw new InvalidRequestException(
                    "A data inicial deve ser anterior ou igual à data final.");
        }

        long days = ChronoUnit.DAYS.between(dataInicial, dataFinal) + 1;
        if (days > 31) {
            throw new InvalidRequestException("O período máximo é de 31 dias.");
        }

        Map<LocalDate, DailyTotal> totalsByDay = new LinkedHashMap<>();
        for (LocalDate day = dataInicial; !day.isAfter(dataFinal); day = day.plusDays(1)) {
            totalsByDay.put(day, new DailyTotal());
        }

        LocalDateTime start = dataInicial.atStartOfDay();
        LocalDateTime end = dataFinal.plusDays(1).atStartOfDay();
        List<PaymentModel> payments = repository
                .findByActiveTrueAndPaymentDateTimeGreaterThanEqualAndPaymentDateTimeLessThanOrderByPaymentDateTimeAsc(
                        start, end);

        long totalQuantity = 0;
        BigDecimal totalValue = BigDecimal.ZERO;

        for (PaymentModel payment : payments) {
            LocalDate day = payment.getPaymentDateTime().toLocalDate();
            DailyTotal total = totalsByDay.get(day);
            if (total != null) {
                total.quantity++;
                total.value = total.value.add(payment.getAmount());
                totalQuantity++;
                totalValue = totalValue.add(payment.getAmount());
            }
        }

        List<DailyPaymentItemDTO> daysList = new ArrayList<>();
        for (Map.Entry<LocalDate, DailyTotal> entry : totalsByDay.entrySet()) {
            daysList.add(new DailyPaymentItemDTO(entry.getKey(), entry.getValue().quantity,
                    entry.getValue().value.setScale(2, RoundingMode.HALF_UP)));
        }

        return new DailyPaymentSummaryResponseDTO(daysList, totalQuantity,
                totalValue.setScale(2, RoundingMode.HALF_UP));
    }

    private static class DailyTotal {
        private long quantity = 0;
        private BigDecimal value = BigDecimal.ZERO;
    }
}
