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
@Table(name = "UC26TokenAcesso")
public class AccessTokenModel {
    @Id
    @Column(name = "ticketID")
    private Integer ticketId;

    @Column(name = "tokenAcesso", nullable = false, unique = true)
    private UUID accessToken;

    @Column(name = "validoAte", nullable = false)
    private LocalDateTime validUntil;
}
