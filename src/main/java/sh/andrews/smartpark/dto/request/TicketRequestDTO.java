package sh.andrews.smartpark.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sh.andrews.smartpark.model.ParkingSpaceModel;
import sh.andrews.smartpark.model.TariffModel;
import sh.andrews.smartpark.model.TicketModel;
import sh.andrews.smartpark.model.VehicleModel;

@Getter
@Setter
@NoArgsConstructor
public class TicketRequestDTO {

    @Positive(message = "O ID do veículo deve ser positivo")
    @JsonProperty("veiculoID")
    private Integer vehicleId;

    @Positive(message = "O ID da vaga deve ser positivo")
    @JsonProperty("vagaID")
    private Integer parkingSpaceId;

    @Positive(message = "O ID da tarifa deve ser positivo")
    @JsonProperty("tarifaID")
    private Integer tariffId;

    @JsonProperty("dataHoraEntrada")
    private LocalDateTime entryTime;

    @JsonProperty("dataHoraSaida")
    private LocalDateTime exitTime;

    @JsonProperty("ativo")
    private Boolean active;

    public TicketModel toEntity(VehicleModel vehicle, ParkingSpaceModel parkingSpace, TariffModel tariff) {
        TicketModel ticket = new TicketModel();
        ticket.setVehicle(vehicle);
        ticket.setParkingSpace(parkingSpace);
        ticket.setTariff(tariff);
        ticket.setEntryTime(entryTime == null ? LocalDateTime.now().withNano(0) : entryTime);
        ticket.setExitTime(exitTime);
        ticket.setActive(active == null ? true : active);
        return ticket;
    }
}
