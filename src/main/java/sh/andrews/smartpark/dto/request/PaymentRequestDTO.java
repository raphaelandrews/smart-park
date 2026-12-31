package sh.andrews.smartpark.dto.request;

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
    private Integer ticketID;

    @DecimalMin(value = "0.0", message = "O valor do pagamento não pode ser negativo")
    @Digits(integer = 8, fraction = 2, message = "O valor do pagamento deve ter até 8 dígitos inteiros e 2 decimais")
    private BigDecimal valor;

    private LocalDateTime dataHoraPagamento;

    public PaymentModel toEntity(TicketModel ticket) {
        PaymentModel payment = new PaymentModel();
        payment.setTicket(ticket);
        payment.setAmount(valor);
        payment.setPaymentDateTime(
                dataHoraPagamento == null ? LocalDateTime.now().withNano(0) : dataHoraPagamento);
        payment.setActive(true);
        return payment;
    }
}
