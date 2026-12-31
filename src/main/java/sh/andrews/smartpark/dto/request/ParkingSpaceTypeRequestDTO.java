package sh.andrews.smartpark.dto.request;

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
    private String nome;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    private String descricao;

    @NotNull(message = "Informe se o tipo de vaga exige credencial")
    private Boolean exigeCredencial;

    public ParkingSpaceTypeModel toEntity() {
        ParkingSpaceTypeModel type = new ParkingSpaceTypeModel();
        type.setName(nome);
        type.setDescription(descricao);
        type.setRequiresCredential(exigeCredencial);
        type.setActive(true);
        return type;
    }
}
