package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import sh.andrews.smartpark.model.TariffModel;
import sh.andrews.smartpark.model.VehicleType;

@Getter
@AllArgsConstructor
@ToString
public class TariffResponseDTO {

    @JsonProperty("tarifaID")
    private Integer tariffId;
    @JsonProperty("descricao")
    private String description;
    @JsonProperty("valorPrimeiraHora")
    private BigDecimal firstHourRate;
    @JsonProperty("valorHoraAdicional")
    private BigDecimal additionalHourRate;
    @JsonProperty("toleranciaMinutos")
    private Short toleranceMinutes;
    @JsonProperty("tipoVeiculo")
    private VehicleType vehicleType;
    @JsonProperty("ativo")
    private Boolean active;
    @JsonProperty("dataCadastro")
    private LocalDateTime registrationDate;

    public static TariffResponseDTO fromEntity(TariffModel tariff) {
        return new TariffResponseDTO(tariff.getTariffId(), tariff.getDescription(),
                tariff.getFirstHourRate(), tariff.getAdditionalHourRate(),
                tariff.getToleranceMinutes(), tariff.getVehicleType(), tariff.getActive(),
                tariff.getRegistrationDate());
    }
}
