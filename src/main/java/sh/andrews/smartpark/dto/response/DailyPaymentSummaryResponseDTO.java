package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@ToString
public class DailyPaymentSummaryResponseDTO {

    @JsonProperty("dias")
    private List<DailyPaymentItemDTO> days;
    @JsonProperty("quantidadeGeral")
    private Long totalQuantity;
    @JsonProperty("valorTotalGeral")
    private BigDecimal grandTotalAmount;
}
