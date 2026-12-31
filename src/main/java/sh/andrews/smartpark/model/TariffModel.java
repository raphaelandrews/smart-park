package sh.andrews.smartpark.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Tarifa")
public class TariffModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tarifaID")
    private Integer tariffId;

    @Column(name = "descricao", length = 255, nullable = false, unique = true)
    private String description;

    @Column(name = "valorPrimeiraHora", precision = 10, scale = 2, nullable = false)
    private BigDecimal firstHourRate;

    @Column(name = "valorHoraAdicional", precision = 10, scale = 2, nullable = false)
    private BigDecimal additionalHourRate;

    @Column(name = "toleranciaMinutos", nullable = false)
    private Short toleranceMinutes;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipoVeiculo", length = 20)
    private VehicleType vehicleType;

    @Column(name = "ativo", nullable = false)
    private Boolean active;

    @Column(name = "dataCadastro", nullable = false, updatable = false)
    private LocalDateTime registrationDate;

    @Column(name = "dataAtualizacao")
    private LocalDateTime updateDate;

    @PrePersist
    private void uponRegistration() {
        registrationDate = LocalDateTime.now();
    }

    @PreUpdate
    private void uponUpdate() {
        updateDate = LocalDateTime.now();
    }
}
