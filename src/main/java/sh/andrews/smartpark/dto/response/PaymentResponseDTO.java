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
public class PaymentResponseDTO {

    @JsonProperty("pagamentoID")
    private Integer paymentId;
    @JsonProperty("ticketID")
    private Integer ticketId;
    @JsonProperty("valor")
    private BigDecimal amount;
    @JsonProperty("dataHoraPagamento")
    private LocalDateTime paymentDateTime;
    @JsonProperty("dataCadastro")
    private LocalDateTime registrationDate;

    public static PaymentResponseDTO fromEntity(PaymentModel payment) {
        return new PaymentResponseDTO(payment.getPaymentId(), payment.getTicket().getTicketId(),
                payment.getAmount(), payment.getPaymentDateTime(), payment.getRegistrationDate());
    }
}
