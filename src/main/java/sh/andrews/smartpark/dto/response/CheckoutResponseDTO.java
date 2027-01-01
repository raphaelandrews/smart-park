package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@ToString
public class CheckoutResponseDTO {

    @JsonProperty("ticketID")
    private Integer ticketId;
    @JsonProperty("pagamentoID")
    private Integer paymentId;
    @JsonProperty("dataHoraSaida")
    private LocalDateTime exitTime;
    @JsonProperty("valorPago")
    private BigDecimal paidAmount;
}
