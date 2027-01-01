package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@ToString
public class DeactivateParkingSpaceTypeResponseDTO {

    @JsonProperty("tipoVagaID")
    private Integer parkingSpaceTypeId;
    @JsonProperty("quantidadeVagasInativadas")
    private Long deactivatedParkingSpaces;
}
