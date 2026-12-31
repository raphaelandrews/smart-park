package sh.andrews.smartpark.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CheckoutResponseDTO {

    private Integer ticketID;
    private Integer pagamentoID;
    private LocalDateTime dataHoraSaida;
    private BigDecimal valorPago;
}
