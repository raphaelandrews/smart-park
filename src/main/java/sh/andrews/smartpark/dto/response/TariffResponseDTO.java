package sh.andrews.smartpark.dto.response;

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

    private Integer tarifaID;
    private String descricao;
    private BigDecimal valorPrimeiraHora;
    private BigDecimal valorHoraAdicional;
    private Short toleranciaMinutos;
    private VehicleType tipoVeiculo;
    private Boolean ativo;
    private LocalDateTime dataCadastro;

    public static TariffResponseDTO fromEntity(TariffModel tariff) {
        return new TariffResponseDTO(tariff.getTariffId(), tariff.getDescription(),
                tariff.getFirstHourRate(), tariff.getAdditionalHourRate(),
                tariff.getToleranceMinutes(), tariff.getVehicleType(), tariff.getActive(),
                tariff.getRegistrationDate());
    }
}
