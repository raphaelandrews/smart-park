package sh.andrews.smartpark.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RenewAccessTokenRequestDTO {

    @NotNull(message = "A validade em minutos é obrigatória")
    @Min(value = 1, message = "A validade deve ser de 1 a 60 minutos")
    @Max(value = 60, message = "A validade deve ser de 1 a 60 minutos")
    @JsonProperty("validadeMinutos")
    private Integer validityMinutes;
}
