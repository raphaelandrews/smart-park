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
public class TicketEntryRequestDTO {

    @NotNull(message = "O veículo é obrigatório")
    @Positive(message = "O ID do veículo deve ser positivo")
    private Integer veiculoID;

    @NotNull(message = "A vaga é obrigatória")
    @Positive(message = "O ID da vaga deve ser positivo")
    private Integer vagaID;

    @NotNull(message = "A tarifa é obrigatória")
    @Positive(message = "O ID da tarifa deve ser positivo")
    private Integer tarifaID;

    private LocalDateTime dataHoraEntrada;
}
