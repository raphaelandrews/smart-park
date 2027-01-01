package sh.andrews.smartpark.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ParkingSpaceBlockRequestDTO {
    @JsonProperty("bloqueada")
    private Boolean blocked;
    @JsonProperty("motivoBloqueio")
    private String blockingReason;
}
