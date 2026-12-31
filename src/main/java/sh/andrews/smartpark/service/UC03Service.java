package sh.andrews.smartpark.service;

import java.math.BigDecimal;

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
public class UC03Service {

    private final TariffRepository repository;

    public UC03Service(TariffRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<TariffResponseDTO> consultar(BigDecimal minimo, BigDecimal maximo, Pageable pageable) {
        if (minimo.signum() < 0 || maximo.signum() < 0
                || minimo.scale() > 2 || maximo.scale() > 2
                || minimo.compareTo(maximo) > 0) {
            throw new InvalidRequestException(
                    "Informe uma faixa não negativa, ordenada e com até duas casas decimais.");
        }

        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("firstHourRate", "tariffId"));

        return repository
                .findByActiveTrueAndFirstHourRateBetween(minimo, maximo, ordem)
                .map(TariffResponseDTO::fromEntity);
    }
}
