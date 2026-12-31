package sh.andrews.smartpark.dto.response;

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

    private Integer ticketID;
    private UUID qrCodeToken;
    private Integer veiculoID;
    private Integer vagaID;
    private Integer tarifaID;
    private LocalDateTime dataHoraEntrada;
    private LocalDateTime dataHoraSaida;
    private Boolean ativo;
    private LocalDateTime dataCadastro;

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
