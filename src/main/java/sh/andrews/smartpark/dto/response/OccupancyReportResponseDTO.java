package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@ToString
public class OccupancyReportResponseDTO {

    @JsonProperty("inicio")
    private LocalDateTime start;
    @JsonProperty("fim")
    private LocalDateTime end;
    @JsonProperty("picoSimultaneo")
    private Long peakSimultaneous;
    @JsonProperty("primeiroHorarioDoPico")
    private LocalDateTime firstPeakTime;
    @JsonProperty("segundosOcupados")
    private Long occupiedSeconds;
}
