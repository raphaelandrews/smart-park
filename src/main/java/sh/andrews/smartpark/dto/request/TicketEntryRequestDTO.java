package sh.andrews.smartpark.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TicketEntryRequestDTO {

    @NotNull(message = "O veículo é obrigatório")
    @Positive(message = "O ID do veículo deve ser positivo")
    @JsonProperty("veiculoID")
    private Integer vehicleId;

    @NotNull(message = "A vaga é obrigatória")
    @Positive(message = "O ID da vaga deve ser positivo")
    @JsonProperty("vagaID")
    private Integer parkingSpaceId;

    @NotNull(message = "A tarifa é obrigatória")
    @Positive(message = "O ID da tarifa deve ser positivo")
    @JsonProperty("tarifaID")
    private Integer tariffId;

    @JsonProperty("dataHoraEntrada")
    private LocalDateTime entryTime;
}
