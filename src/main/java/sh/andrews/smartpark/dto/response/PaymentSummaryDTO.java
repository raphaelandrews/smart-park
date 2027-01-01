package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import sh.andrews.smartpark.model.PaymentModel;

@Getter
@AllArgsConstructor
@ToString
public class PaymentSummaryDTO {

    @JsonProperty("pagamentoID")
    private Integer paymentId;
    @JsonProperty("valor")
    private BigDecimal amount;
    @JsonProperty("dataHoraPagamento")
    private LocalDateTime paymentDateTime;

    public static PaymentSummaryDTO fromEntity(PaymentModel payment) {
        return new PaymentSummaryDTO(payment.getPaymentId(), payment.getAmount(),
                payment.getPaymentDateTime());
    }
}
