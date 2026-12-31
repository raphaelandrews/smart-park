package sh.andrews.smartpark.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.OccupancyReportResponseDTO;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.model.TicketModel;
import sh.andrews.smartpark.repository.TicketRepository;

@Service
public class UC30Service {

    private final TicketRepository ticketRepository;

    public UC30Service(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Transactional(readOnly = true)
    public OccupancyReportResponseDTO consultar(LocalDateTime inicio, LocalDateTime fim) {
        if (!inicio.isBefore(fim)) {
            throw new InvalidRequestException("O início deve ser anterior ao fim.");
        }
        if (fim.isAfter(inicio.plusDays(31))) {
            throw new InvalidRequestException("O intervalo máximo é de 31 dias.");
        }

        List<TicketModel> tickets = ticketRepository
                .findByActiveTrueAndParkingSpaceIsNotNull();

        List<OccupancyEvent> events = new ArrayList<>();
        long occupiedSeconds = 0;

        for (TicketModel ticket : tickets) {
            if (ticket.getEntryTime() == null) {
                continue;
            }

            LocalDateTime start = ticket.getEntryTime().isBefore(inicio)
                    ? inicio
                    : ticket.getEntryTime();
            LocalDateTime rawEnd = ticket.getExitTime() == null
                    ? fim
                    : ticket.getExitTime();
            LocalDateTime end = rawEnd.isAfter(fim) ? fim : rawEnd;

            if (!start.isBefore(end)) {
                continue;
            }

            occupiedSeconds += Duration.between(start, end).getSeconds();
            events.add(new OccupancyEvent(start, 1));
            events.add(new OccupancyEvent(end, -1));
        }

        events.sort(Comparator.comparing((OccupancyEvent event) -> event.time)
                .thenComparing(event -> event.delta));

        long current = 0;
        long peak = 0;
        LocalDateTime peakTime = null;

        for (OccupancyEvent event : events) {
            current += event.delta;
            if (current > peak) {
                peak = current;
                peakTime = event.time;
            }
        }

        return new OccupancyReportResponseDTO(inicio, fim, peak, peakTime, occupiedSeconds);
    }

    private static class OccupancyEvent {
        private final LocalDateTime time;
        private final int delta;

        private OccupancyEvent(LocalDateTime time, int delta) {
            this.time = time;
            this.delta = delta;
        }
    }
}
