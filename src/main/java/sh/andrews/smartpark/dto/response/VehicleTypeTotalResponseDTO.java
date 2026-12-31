package sh.andrews.smartpark.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import sh.andrews.smartpark.model.VehicleType;

@Getter
@AllArgsConstructor
public class VehicleTypeTotalResponseDTO {

    private VehicleType tipo;
    private Long total;
}
