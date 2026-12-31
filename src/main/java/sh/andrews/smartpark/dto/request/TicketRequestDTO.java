package sh.andrews.smartpark.dto.request;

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
    private Integer veiculoID;

    @Positive(message = "O ID da vaga deve ser positivo")
    private Integer vagaID;

    @Positive(message = "O ID da tarifa deve ser positivo")
    private Integer tarifaID;

    private LocalDateTime dataHoraEntrada;

    private LocalDateTime dataHoraSaida;

    private Boolean ativo;

    public TicketModel toEntity(VehicleModel vehicle, ParkingSpaceModel parkingSpace, TariffModel tariff) {
        TicketModel ticket = new TicketModel();
        ticket.setVehicle(vehicle);
        ticket.setParkingSpace(parkingSpace);
        ticket.setTariff(tariff);
        ticket.setEntryTime(dataHoraEntrada == null ? LocalDateTime.now().withNano(0) : dataHoraEntrada);
        ticket.setExitTime(dataHoraSaida);
        ticket.setActive(ativo == null ? true : ativo);
        return ticket;
    }
}
