package sh.andrews.smartpark.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class OccupancyReportResponseDTO {

    private LocalDateTime inicio;
    private LocalDateTime fim;
    private Long picoSimultaneo;
    private LocalDateTime primeiroHorarioDoPico;
    private Long segundosOcupados;
}
