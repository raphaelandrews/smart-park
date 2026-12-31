package sh.andrews.smartpark.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TicketPriceSimulationResponseDTO {

    private Integer ticketID;
    private LocalDateTime saidaSimulada;
    private Long duracaoSegundos;
    private Long horasAdicionais;
    private BigDecimal valorDevido;
}
