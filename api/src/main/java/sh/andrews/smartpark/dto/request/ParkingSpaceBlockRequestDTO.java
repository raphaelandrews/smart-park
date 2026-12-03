package sh.andrews.smartpark.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ParkingSpaceBlockRequestDTO {

  @JsonAlias("bloqueada")
  private Boolean blocked;

  @JsonAlias("motivoBloqueio")
  private String blockingReason;
}
