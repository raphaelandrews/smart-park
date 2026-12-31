package sh.andrews.smartpark.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ParkingSpaceAvailabilityResponseDTO {

    private Integer tipoVagaID;
    private Long total;
    private Long bloqueadas;
    private Long ocupadas;
    private Long livres;
}
