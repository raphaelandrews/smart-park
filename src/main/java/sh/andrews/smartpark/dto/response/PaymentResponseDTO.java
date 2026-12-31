package sh.andrews.smartpark.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import sh.andrews.smartpark.model.PaymentModel;

@Getter
@AllArgsConstructor
@ToString
public class PaymentResponseDTO {

    private Integer pagamentoID;
    private Integer ticketID;
    private BigDecimal valor;
    private LocalDateTime dataHoraPagamento;
    private LocalDateTime dataCadastro;

    public static PaymentResponseDTO fromEntity(PaymentModel payment) {
        return new PaymentResponseDTO(payment.getPaymentId(), payment.getTicket().getTicketId(),
                payment.getAmount(), payment.getPaymentDateTime(), payment.getRegistrationDate());
    }
}
