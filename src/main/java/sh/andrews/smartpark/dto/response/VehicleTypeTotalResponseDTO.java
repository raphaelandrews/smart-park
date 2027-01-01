package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import sh.andrews.smartpark.model.VehicleType;

@Getter
@AllArgsConstructor
@ToString
public class VehicleTypeTotalResponseDTO {

    @JsonProperty("tipo")
    private VehicleType type;
    private Long total;
}
