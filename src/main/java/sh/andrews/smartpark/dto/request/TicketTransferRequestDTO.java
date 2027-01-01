package sh.andrews.smartpark.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TicketTransferRequestDTO {

    @NotNull(message = "A vaga de destino é obrigatória")
    @Positive(message = "O ID da vaga de destino deve ser positivo")
    @JsonProperty("vagaDestinoID")
    private Integer destinationParkingSpaceId;
}
