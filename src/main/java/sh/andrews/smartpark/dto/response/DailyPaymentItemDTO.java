package sh.andrews.smartpark.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DailyPaymentItemDTO {

    private LocalDate data;
    private Long quantidade;
    private BigDecimal valorTotal;
}
