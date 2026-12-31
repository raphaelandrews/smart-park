package sh.andrews.smartpark.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TicketSummaryResponseDTO {

    private Integer ticketID;
    private String placa;
    private String modelo;
    private String codigoVaga;
    private String descricaoTarifa;
    private LocalDateTime dataHoraEntrada;
    private LocalDateTime dataHoraSaida;
    private PaymentSummaryDTO pagamento;
}
