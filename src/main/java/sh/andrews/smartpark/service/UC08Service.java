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
    public Page<TariffResponseDTO> find(Integer minimumMinutes, Integer maximumMinutes,
            Pageable pageable) {
        if (minimumMinutes < 0 || maximumMinutes < 0 || minimumMinutes > 32767 || maximumMinutes > 32767
                || minimumMinutes > maximumMinutes) {
            throw new InvalidRequestException(
                    "Os limites de tolerância devem estar entre 0 e 32767 minutos, "
                            + "com minutosMin <= minutosMax.");
        }

        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("toleranceMinutes", "tariffId"));

        return repository.findByActiveTrueAndToleranceMinutesBetween(
                minimumMinutes.shortValue(), maximumMinutes.shortValue(), ordem)
                .map(TariffResponseDTO::fromEntity);
    }
}
