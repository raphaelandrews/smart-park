package sh.andrews.smartpark.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sh.andrews.smartpark.model.ParkingSpaceTypeModel;

@Getter
@Setter
@NoArgsConstructor
public class ParkingSpaceTypeRequestDTO {

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    @JsonProperty("nome")
    private String name;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    @JsonProperty("descricao")
    private String description;

    @NotNull(message = "Informe se o tipo de vaga exige credencial")
    @JsonProperty("exigeCredencial")
    private Boolean requiresCredential;

    public ParkingSpaceTypeModel toEntity() {
        ParkingSpaceTypeModel type = new ParkingSpaceTypeModel();
        type.setName(name);
        type.setDescription(description);
        type.setRequiresCredential(requiresCredential);
        type.setActive(true);
        return type;
    }
}
