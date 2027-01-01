package sh.andrews.smartpark.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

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
    @JsonProperty("codigo")
    private String code;

    @NotNull(message = "O tipo da vaga é obrigatório")
    @Positive(message = "O ID do tipo da vaga deve ser positivo")
    @JsonProperty("tipoVagaID")
    private Integer parkingSpaceTypeId;

    @JsonProperty("bloqueada")
    private Boolean blocked;

    @Size(max = 255, message = "O motivo do bloqueio deve ter no máximo 255 caracteres")
    @JsonProperty("motivoBloqueio")
    private String blockingReason;

    public ParkingSpaceModel toEntity(ParkingSpaceTypeModel type) {
        ParkingSpaceModel space = new ParkingSpaceModel();
        space.setCode(code);
        space.setType(type);
        space.setBlocked(blocked != null && blocked);
        space.setBlockingReason(blockingReason);
        space.setActive(true);
        return space;
    }
}
