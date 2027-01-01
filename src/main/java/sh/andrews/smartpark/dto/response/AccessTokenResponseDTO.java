package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@ToString
public class AccessTokenResponseDTO {

    @JsonProperty("ticketID")
    private Integer ticketId;
    @JsonProperty("tokenAcesso")
    private UUID accessToken;
    @JsonProperty("validoAte")
    private LocalDateTime validUntil;
}
