package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@ToString
public class TicketSummaryResponseDTO {

    @JsonProperty("ticketID")
    private Integer ticketId;
    @JsonProperty("placa")
    private String licensePlate;
    @JsonProperty("modelo")
    private String model;
    @JsonProperty("codigoVaga")
    private String parkingSpaceCode;
    @JsonProperty("descricaoTarifa")
    private String tariffDescription;
    @JsonProperty("dataHoraEntrada")
    private LocalDateTime entryTime;
    @JsonProperty("dataHoraSaida")
    private LocalDateTime exitTime;
    @JsonProperty("pagamento")
    private PaymentSummaryDTO payment;
}
