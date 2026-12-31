package sh.andrews.smartpark.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import sh.andrews.smartpark.model.PaymentModel;

@Getter
@AllArgsConstructor
public class PaymentSummaryDTO {

    private Integer pagamentoID;
    private BigDecimal valor;
    private LocalDateTime dataHoraPagamento;

    public static PaymentSummaryDTO fromEntity(PaymentModel payment) {
        return new PaymentSummaryDTO(payment.getPaymentId(), payment.getAmount(),
                payment.getPaymentDateTime());
    }
}
