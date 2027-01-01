package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import sh.andrews.smartpark.model.ParkingSpaceModel;

@Getter
@AllArgsConstructor
@ToString
public class ParkingSpaceResponseDTO {

    @JsonProperty("vagaID")
    private Integer parkingSpaceId;
    @JsonProperty("codigo")
    private String code;
    @JsonProperty("tipoVagaID")
    private Integer parkingSpaceTypeId;
    @JsonProperty("bloqueada")
    private Boolean blocked;
    @JsonProperty("motivoBloqueio")
    private String blockingReason;
    @JsonProperty("ativo")
    private Boolean active;
    @JsonProperty("dataCadastro")
    private LocalDateTime registrationDate;

    public static ParkingSpaceResponseDTO fromEntity(ParkingSpaceModel space) {
        return new ParkingSpaceResponseDTO(space.getParkingSpaceId(), space.getCode(),
                space.getType().getParkingSpaceTypeId(), space.getBlocked(),
                space.getBlockingReason(), space.getActive(), space.getRegistrationDate());
    }
}
