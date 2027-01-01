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
public class TicketPriceSimulationResponseDTO {

    @JsonProperty("ticketID")
    private Integer ticketId;
    @JsonProperty("saidaSimulada")
    private LocalDateTime simulatedExit;
    @JsonProperty("duracaoSegundos")
    private Long durationSeconds;
    @JsonProperty("horasAdicionais")
    private Long additionalHours;
    @JsonProperty("valorDevido")
    private BigDecimal amountDue;
}
