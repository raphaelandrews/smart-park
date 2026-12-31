package sh.andrews.smartpark.service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.repository.TicketRepository;

@Service
public class UC10Service {

    private final TicketRepository repository;

    public UC10Service(TicketRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<TicketResponseDTO> consultar(LocalDateTime inicio, LocalDateTime fim,
            Pageable pageable) {
        if (!inicio.isBefore(fim)) {
            throw new InvalidRequestException("O início deve ser anterior ao fim.");
        }

        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("entryTime", "ticketId"));

        return repository
                .findByActiveTrueAndEntryTimeGreaterThanEqualAndEntryTimeLessThan(
                        inicio, fim, ordem)
                .map(TicketResponseDTO::fromEntity);
    }
}
