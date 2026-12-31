package sh.andrews.smartpark.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import sh.andrews.smartpark.model.ParkingSpaceTypeModel;

@Getter
@AllArgsConstructor
@ToString
public class ParkingSpaceTypeResponseDTO {

    private Integer tipoVagaID;
    private String nome;
    private String descricao;
    private Boolean exigeCredencial;
    private Boolean ativo;
    private LocalDateTime dataCadastro;

    public static ParkingSpaceTypeResponseDTO fromEntity(ParkingSpaceTypeModel type) {
        return new ParkingSpaceTypeResponseDTO(type.getParkingSpaceTypeId(), type.getName(),
                type.getDescription(), type.getRequiresCredential(), type.getActive(),
                type.getRegistrationDate());
    }
}
