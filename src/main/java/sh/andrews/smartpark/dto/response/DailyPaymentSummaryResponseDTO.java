package sh.andrews.smartpark.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DailyPaymentSummaryResponseDTO {

    private List<DailyPaymentItemDTO> dias;
    private Long quantidadeGeral;
    private BigDecimal valorTotalGeral;
}
