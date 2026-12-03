package sh.andrews.smartpark.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.TariffResponseDTO;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.repository.TariffRepository;

@Service
public class UC08Service {

  private final TariffRepository repository;

  public UC08Service(TariffRepository repository) {
    this.repository = repository;
  }

  @Transactional(readOnly = true)
  public Page<TariffResponseDTO> findByTolerance(Integer minimum, Integer maximum,
      Pageable pageable) {
    if (minimum < 0 || maximum < 0 || minimum > 32767 || maximum > 32767
        || minimum > maximum)
      throw new InvalidRequestException(
          "Os limites de tolerância devem estar entre 0 e 32767 minutos, "
              + "com minutosMin <= minutosMax.");

    Pageable order = PageRequest.of(
        pageable.getPageNumber(),
        pageable.getPageSize(),
        Sort.by("toleranceMinutes", "id"));

    return repository.findByActiveTrueAndToleranceMinutesBetween(
        minimum.shortValue(), maximum.shortValue(), order)
        .map(TariffResponseDTO::fromEntity);
  }
}
