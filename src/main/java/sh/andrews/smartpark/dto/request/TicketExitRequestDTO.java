package sh.andrews.smartpark.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TicketExitRequestDTO {

    @NotNull(message = "A data e hora de saída é obrigatória")
    @JsonProperty("dataHoraSaida")
    private LocalDateTime exitTime;
}
