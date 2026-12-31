package sh.andrews.smartpark.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import sh.andrews.smartpark.model.ParkingSpaceModel;

@Getter
@AllArgsConstructor
@ToString
public class ParkingSpaceResponseDTO {

    private Integer vagaID;
    private String codigo;
    private Integer tipoVagaID;
    private Boolean bloqueada;
    private String motivoBloqueio;
    private Boolean ativo;
    private LocalDateTime dataCadastro;

    public static ParkingSpaceResponseDTO fromEntity(ParkingSpaceModel space) {
        return new ParkingSpaceResponseDTO(space.getParkingSpaceId(), space.getCode(),
                space.getType().getParkingSpaceTypeId(), space.getBlocked(),
                space.getBlockingReason(), space.getActive(), space.getRegistrationDate());
    }
}
