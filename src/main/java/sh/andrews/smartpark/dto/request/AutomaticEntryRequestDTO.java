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
public class AutomaticEntryRequestDTO {

    @NotNull(message = "O veículo é obrigatório")
    @Positive(message = "O ID do veículo deve ser positivo")
    @JsonProperty("veiculoID")
    private Integer vehicleId;

    @NotNull(message = "A tarifa é obrigatória")
    @Positive(message = "O ID da tarifa deve ser positivo")
    @JsonProperty("tarifaID")
    private Integer tariffId;

    @NotNull(message = "O tipo de vaga é obrigatório")
    @Positive(message = "O ID do tipo de vaga deve ser positivo")
    @JsonProperty("tipoVagaID")
    private Integer parkingSpaceTypeId;

    @NotNull(message = "Informe se a credencial foi apresentada")
    @JsonProperty("credencialApresentada")
    private Boolean credentialPresented;

    @JsonProperty("dataHoraEntrada")
    private LocalDateTime entryTime;
}
