package sh.andrews.smartpark.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Vaga")
public class ParkingSpaceModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vagaID")
    private Integer parkingSpaceId;

    @Column(name = "codigo", length = 20, nullable = false, unique = true)
    private String code;

    @Column(name = "bloqueada", nullable = false)
    private Boolean blocked;

    @Column(name = "motivoBloqueio", length = 255)
    private String blockingReason;

    @Column(name = "ativo", nullable = false)
    private Boolean active;

    @Column(name = "dataCadastro", nullable = false, updatable = false)
    private LocalDateTime registrationDate;

    @Column(name = "dataAtualizacao")
    private LocalDateTime updateDate;

    @ManyToOne
    @JoinColumn(name = "tipoVagaID", nullable = false)
    private ParkingSpaceTypeModel type;

    @PrePersist
    private void uponRegistration() {
        registrationDate = LocalDateTime.now();
    }

    @PreUpdate
    private void uponUpdate() {
        updateDate = LocalDateTime.now();
    }
}
