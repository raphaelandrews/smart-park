package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import sh.andrews.smartpark.model.TicketModel;

@Getter
@AllArgsConstructor
@ToString
public class TicketResponseDTO {

    @JsonProperty("ticketID")
    private Integer ticketId;
    private UUID qrCodeToken;
    @JsonProperty("veiculoID")
    private Integer vehicleId;
    @JsonProperty("vagaID")
    private Integer parkingSpaceId;
    @JsonProperty("tarifaID")
    private Integer tariffId;
    @JsonProperty("dataHoraEntrada")
    private LocalDateTime entryTime;
    @JsonProperty("dataHoraSaida")
    private LocalDateTime exitTime;
    @JsonProperty("ativo")
    private Boolean active;
    @JsonProperty("dataCadastro")
    private LocalDateTime registrationDate;

    public static TicketResponseDTO fromEntity(TicketModel ticket) {
        Integer parkingSpaceId = ticket.getParkingSpace() == null
                ? null
                : ticket.getParkingSpace().getParkingSpaceId();

        return new TicketResponseDTO(ticket.getTicketId(), ticket.getQrCodeToken(),
                ticket.getVehicle().getVehicleId(), parkingSpaceId,
                ticket.getTariff().getTariffId(), ticket.getEntryTime(),
                ticket.getExitTime(), ticket.getActive(), ticket.getRegistrationDate());
    }
}
