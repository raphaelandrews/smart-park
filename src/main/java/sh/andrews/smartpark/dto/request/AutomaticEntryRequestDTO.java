package sh.andrews.smartpark.dto.request;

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
    private Integer veiculoID;

    @NotNull(message = "A tarifa é obrigatória")
    @Positive(message = "O ID da tarifa deve ser positivo")
    private Integer tarifaID;

    @NotNull(message = "O tipo de vaga é obrigatório")
    @Positive(message = "O ID do tipo de vaga deve ser positivo")
    private Integer tipoVagaID;

    @NotNull(message = "Informe se a credencial foi apresentada")
    private Boolean credencialApresentada;

    private LocalDateTime dataHoraEntrada;
}
