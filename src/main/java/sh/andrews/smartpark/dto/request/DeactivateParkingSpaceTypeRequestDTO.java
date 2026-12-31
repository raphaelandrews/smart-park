package sh.andrews.smartpark.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DeactivateParkingSpaceTypeRequestDTO {

    @NotNull(message = "Informe o campo confirmar")
    private Boolean confirmar;
}
