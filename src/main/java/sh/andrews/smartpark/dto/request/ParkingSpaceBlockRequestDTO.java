package sh.andrews.smartpark.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ParkingSpaceBlockRequestDTO {
    private Boolean bloqueada;
    private String motivoBloqueio;
}
