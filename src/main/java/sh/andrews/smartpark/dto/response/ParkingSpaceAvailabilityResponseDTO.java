package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@ToString
public class ParkingSpaceAvailabilityResponseDTO {

    @JsonProperty("tipoVagaID")
    private Integer parkingSpaceTypeId;
    private Long total;
    @JsonProperty("bloqueadas")
    private Long blockedCount;
    @JsonProperty("ocupadas")
    private Long occupiedCount;
    @JsonProperty("livres")
    private Long freeCount;
}
