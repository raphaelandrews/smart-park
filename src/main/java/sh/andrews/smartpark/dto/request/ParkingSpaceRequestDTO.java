package sh.andrews.smartpark.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sh.andrews.smartpark.model.ParkingSpaceModel;
import sh.andrews.smartpark.model.ParkingSpaceTypeModel;

@Getter
@Setter
@NoArgsConstructor
public class ParkingSpaceRequestDTO {

    @NotBlank(message = "O código é obrigatório")
    @Size(max = 20, message = "O código deve ter no máximo 20 caracteres")
    private String codigo;

    @NotNull(message = "O tipo da vaga é obrigatório")
    @Positive(message = "O ID do tipo da vaga deve ser positivo")
    private Integer tipoVagaID;

    private Boolean bloqueada;

    @Size(max = 255, message = "O motivo do bloqueio deve ter no máximo 255 caracteres")
    private String motivoBloqueio;

    public ParkingSpaceModel toEntity(ParkingSpaceTypeModel type) {
        ParkingSpaceModel space = new ParkingSpaceModel();
        space.setCode(codigo);
        space.setType(type);
        space.setBlocked(bloqueada != null && bloqueada);
        space.setBlockingReason(motivoBloqueio);
        space.setActive(true);
        return space;
    }
}
