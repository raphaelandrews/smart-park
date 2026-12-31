package sh.andrews.smartpark.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DeactivateParkingSpaceTypeResponseDTO {

    private Integer tipoVagaID;
    private Long quantidadeVagasInativadas;
}
