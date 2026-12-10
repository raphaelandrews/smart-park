package sh.andrews.smartpark.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import sh.andrews.smartpark.model.enums.VehicleType;

@Getter
@AllArgsConstructor
public class VehicleTypeTotalResponseDTO {

  private VehicleType vehicleType;
  private Long total;
}
