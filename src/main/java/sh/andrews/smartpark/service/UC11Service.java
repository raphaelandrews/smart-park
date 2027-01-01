package sh.andrews.smartpark.service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.PaymentResponseDTO;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.repository.PaymentRepository;

@Service
public class UC11Service {

    private final PaymentRepository repository;

    public UC11Service(PaymentRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<PaymentResponseDTO> find(LocalDateTime start, LocalDateTime end,
            Pageable pageable) {
        if (!start.isBefore(end)) {
            throw new InvalidRequestException("O início deve ser anterior ao fim.");
        }

        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("paymentDateTime", "paymentId"));

        return repository
                .findByActiveTrueAndPaymentDateTimeGreaterThanEqualAndPaymentDateTimeLessThan(
                        start, end, ordem)
                .map(PaymentResponseDTO::fromEntity);
    }
}
