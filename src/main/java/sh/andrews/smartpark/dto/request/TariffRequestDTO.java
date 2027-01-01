package sh.andrews.smartpark.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sh.andrews.smartpark.model.TariffModel;
import sh.andrews.smartpark.model.VehicleType;

@Getter
@Setter
@NoArgsConstructor
public class TariffRequestDTO {

    @NotBlank(message = "A descrição é obrigatória")
    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    @JsonProperty("descricao")
    private String description;

    @NotNull(message = "O valor da primeira hora é obrigatório")
    @DecimalMin(value = "0.0", message = "O valor da primeira hora não pode ser negativo")
    @Digits(integer = 8, fraction = 2, message = "O valor da primeira hora deve ter até 8 dígitos inteiros e 2 decimais")
    @JsonProperty("valorPrimeiraHora")
    private BigDecimal firstHourRate;

    @NotNull(message = "O valor da hora adicional é obrigatório")
    @DecimalMin(value = "0.0", message = "O valor da hora adicional não pode ser negativo")
    @Digits(integer = 8, fraction = 2, message = "O valor da hora adicional deve ter até 8 dígitos inteiros e 2 decimais")
    @JsonProperty("valorHoraAdicional")
    private BigDecimal additionalHourRate;

    @NotNull(message = "Os minutos de tolerância são obrigatórios")
    @PositiveOrZero(message = "Os minutos de tolerância não podem ser negativos")
    @JsonProperty("toleranciaMinutos")
    private Short toleranceMinutes;

    @JsonProperty("tipoVeiculo")
    private VehicleType vehicleType;

    public TariffModel toEntity() {
        TariffModel tariff = new TariffModel();
        tariff.setDescription(description);
        tariff.setFirstHourRate(firstHourRate);
        tariff.setAdditionalHourRate(additionalHourRate);
        tariff.setToleranceMinutes(toleranceMinutes);
        tariff.setVehicleType(vehicleType);
        tariff.setActive(true);
        return tariff;
    }
}
