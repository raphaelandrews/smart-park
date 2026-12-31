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
    public Page<TariffResponseDTO> consultar(Integer minutosMin, Integer minutosMax,
            Pageable pageable) {
        if (minutosMin < 0 || minutosMax < 0 || minutosMin > 32767 || minutosMax > 32767
                || minutosMin > minutosMax) {
            throw new InvalidRequestException(
                    "Os limites de tolerância devem estar entre 0 e 32767 minutos, "
                            + "com minutosMin <= minutosMax.");
        }

        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("toleranceMinutes", "tariffId"));

        return repository.findByActiveTrueAndToleranceMinutesBetween(
                minutosMin.shortValue(), minutosMax.shortValue(), ordem)
                .map(TariffResponseDTO::fromEntity);
    }
}
