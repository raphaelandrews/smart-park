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
  public Page<TicketResponseDTO> findByEntryPeriod(LocalDateTime start, LocalDateTime end,
      Pageable pageable) {
    if (!start.isBefore(end))
      throw new InvalidRequestException("O início deve ser anterior ao fim.");

    Pageable order = PageRequest.of(
        pageable.getPageNumber(),
        pageable.getPageSize(),
        Sort.by("entryTime", "id"));

    return repository.findByActiveTrueAndEntryTimeGreaterThanEqualAndEntryTimeLessThan(
        start, end, order)
        .map(TicketResponseDTO::fromEntity);
  }
}
