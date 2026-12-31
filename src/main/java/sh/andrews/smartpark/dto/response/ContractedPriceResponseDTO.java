package sh.andrews.smartpark.dto.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import sh.andrews.smartpark.model.ContractedPriceModel;

@Getter
@AllArgsConstructor
public class ContractedPriceResponseDTO {

    private Integer ticketID;
    private BigDecimal valorPrimeiraHoraAplicado;
    private BigDecimal valorHoraAdicionalAplicado;
    private Short toleranciaMinutosAplicada;

    public static ContractedPriceResponseDTO fromEntity(ContractedPriceModel price) {
        return new ContractedPriceResponseDTO(price.getTicketId(), price.getFirstHourRate(),
                price.getAdditionalHourRate(), price.getToleranceMinutes());
    }
}
