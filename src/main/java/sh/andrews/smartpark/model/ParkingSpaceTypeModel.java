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
@Table(name = "TipoVaga")
public class ParkingSpaceTypeModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tipoVagaID")
    private Integer parkingSpaceTypeId;

    @Column(name = "nome", length = 100, nullable = false, unique = true)
    private String name;

    @Column(name = "descricao", length = 255)
    private String description;

    @Column(name = "exigeCredencial", nullable = false)
    private Boolean requiresCredential;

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
