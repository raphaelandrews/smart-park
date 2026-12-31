package sh.andrews.smartpark.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.repository.TicketRepository;

@Service
public class UC22Service {

    private final TicketRepository repository;

    public UC22Service(TicketRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<TicketResponseDTO> consultar(Pageable pageable) {
        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("entryTime", "ticketId"));

        return repository.findByActiveTrueAndExitTimeIsNull(ordem)
                .map(TicketResponseDTO::fromEntity);
    }
}
