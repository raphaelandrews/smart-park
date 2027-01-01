package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import sh.andrews.smartpark.model.ContractedPriceModel;

@Getter
@AllArgsConstructor
@ToString
public class ContractedPriceResponseDTO {

    @JsonProperty("ticketID")
    private Integer ticketId;
    @JsonProperty("valorPrimeiraHoraAplicado")
    private BigDecimal appliedFirstHourRate;
    @JsonProperty("valorHoraAdicionalAplicado")
    private BigDecimal appliedAdditionalHourRate;
    @JsonProperty("toleranciaMinutosAplicada")
    private Short appliedToleranceMinutes;

    public static ContractedPriceResponseDTO fromEntity(ContractedPriceModel price) {
        return new ContractedPriceResponseDTO(price.getTicketId(), price.getFirstHourRate(),
                price.getAdditionalHourRate(), price.getToleranceMinutes());
    }
}
