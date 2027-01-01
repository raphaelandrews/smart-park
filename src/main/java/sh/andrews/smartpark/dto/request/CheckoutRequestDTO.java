package sh.andrews.smartpark.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CheckoutRequestDTO {

    @NotNull(message = "A data e hora de saída é obrigatória")
    @JsonProperty("dataHoraSaida")
    private LocalDateTime exitTime;

    @NotNull(message = "O valor pago é obrigatório")
    @DecimalMin(value = "0.0", message = "O valor pago não pode ser negativo")
    @Digits(integer = 8, fraction = 2, message = "O valor pago deve ter até 8 dígitos inteiros e 2 decimais")
    @JsonProperty("valorPago")
    private BigDecimal paidAmount;
}
