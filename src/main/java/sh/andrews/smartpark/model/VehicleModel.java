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
@Table(name = "Veiculo")
public class VehicleModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "veiculoID")
    private Integer vehicleId;

    @Column(name = "placa", length = 10, nullable = false, unique = true)
    private String licensePlate;

    @Column(name = "modelo", length = 100, nullable = false)
    private String model;

    @Column(name = "cor", length = 50, nullable = false)
    private String color;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", length = 20, nullable = false)
    private VehicleType type;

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
