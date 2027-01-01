package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import sh.andrews.smartpark.model.ParkingSpaceTypeModel;

@Getter
@AllArgsConstructor
@ToString
public class ParkingSpaceTypeResponseDTO {

    @JsonProperty("tipoVagaID")
    private Integer parkingSpaceTypeId;
    @JsonProperty("nome")
    private String name;
    @JsonProperty("descricao")
    private String description;
    @JsonProperty("exigeCredencial")
    private Boolean requiresCredential;
    @JsonProperty("ativo")
    private Boolean active;
    @JsonProperty("dataCadastro")
    private LocalDateTime registrationDate;

    public static ParkingSpaceTypeResponseDTO fromEntity(ParkingSpaceTypeModel type) {
        return new ParkingSpaceTypeResponseDTO(type.getParkingSpaceTypeId(), type.getName(),
                type.getDescription(), type.getRequiresCredential(), type.getActive(),
                type.getRegistrationDate());
    }
}
