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
@Table(name = "Pagamento")
public class PaymentModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pagamentoID")
    private Integer paymentId;

    @Column(name = "valor", precision = 10, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "dataHoraPagamento", nullable = false)
    private LocalDateTime paymentDateTime;

    @Column(name = "ativo", nullable = false)
    private Boolean active;

    @Column(name = "dataCadastro", nullable = false, updatable = false)
    private LocalDateTime registrationDate;

    @Column(name = "dataAtualizacao")
    private LocalDateTime updateDate;

    @OneToOne
    @JoinColumn(name = "ticketID", nullable = false, unique = true)
    private TicketModel ticket;

    @PrePersist
    private void uponRegistration() {
        registrationDate = LocalDateTime.now();
    }

    @PreUpdate
    private void uponUpdate() {
        updateDate = LocalDateTime.now();
    }
}
