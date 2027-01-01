package sh.andrews.smartpark.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sh.andrews.smartpark.model.PaymentModel;
import sh.andrews.smartpark.model.TicketModel;

@Getter
@Setter
@NoArgsConstructor
public class PaymentRequestDTO {

    @Positive(message = "O ID do ticket deve ser positivo")
    @JsonProperty("ticketID")
    private Integer ticketId;

    @DecimalMin(value = "0.0", message = "O valor do pagamento não pode ser negativo")
    @Digits(integer = 8, fraction = 2, message = "O valor do pagamento deve ter até 8 dígitos inteiros e 2 decimais")
    @JsonProperty("valor")
    private BigDecimal amount;

    @JsonProperty("dataHoraPagamento")
    private LocalDateTime paymentDateTime;

    public PaymentModel toEntity(TicketModel ticket) {
        PaymentModel payment = new PaymentModel();
        payment.setTicket(ticket);
        payment.setAmount(amount);
        payment.setPaymentDateTime(
                paymentDateTime == null ? LocalDateTime.now().withNano(0) : paymentDateTime);
        payment.setActive(true);
        return payment;
    }
}
