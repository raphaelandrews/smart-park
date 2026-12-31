package sh.andrews.smartpark.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Ticket")
public class TicketModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ticketID")
    private Integer ticketId;

    @Column(name = "qrCodeToken", nullable = false, unique = true)
    private UUID qrCodeToken;

    @Column(name = "dataHoraEntrada", nullable = false)
    private LocalDateTime entryTime;

    @Column(name = "dataHoraSaida")
    private LocalDateTime exitTime;

    @Column(name = "ativo", nullable = false)
    private Boolean active;

    @Column(name = "dataCadastro", nullable = false, updatable = false)
    private LocalDateTime registrationDate;

    @Column(name = "dataAtualizacao")
    private LocalDateTime updateDate;

    @ManyToOne
    @JoinColumn(name = "veiculoID", nullable = false)
    private VehicleModel vehicle;

    @ManyToOne
    @JoinColumn(name = "vagaID")
    private ParkingSpaceModel parkingSpace;

    @ManyToOne
    @JoinColumn(name = "tarifaID", nullable = false)
    private TariffModel tariff;

    @PrePersist
    private void uponRegistration() {
        registrationDate = LocalDateTime.now();
        if (qrCodeToken == null) {
            qrCodeToken = UUID.randomUUID();
        }
    }

    @PreUpdate
    private void uponUpdate() {
        updateDate = LocalDateTime.now();
    }
}
