package sh.andrews.smartpark.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "UC21PrecoContratado")
public class ContractedPriceModel {
    @Id
    @Column(name = "ticketID")
    private Integer ticketId;

    @Column(name = "valorPrimeiraHoraAplicado", precision = 10, scale = 2, nullable = false)
    private BigDecimal firstHourRate;

    @Column(name = "valorHoraAdicionalAplicado", precision = 10, scale = 2, nullable = false)
    private BigDecimal additionalHourRate;

    @Column(name = "toleranciaMinutosAplicada", nullable = false)
    private Short toleranceMinutes;
}
