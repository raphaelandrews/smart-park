package sh.andrews.smartpark.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sh.andrews.smartpark.model.PaymentModel;

@Repository
public interface PaymentRepository extends JpaRepository<PaymentModel, Integer> {
    boolean existsByTicket_TicketId(Integer ticketId);

    Optional<PaymentModel> findByTicket_TicketId(Integer ticketId);

    Optional<PaymentModel> findByTicket_TicketIdAndActiveTrue(Integer ticketId);

    Optional<PaymentModel> findByPaymentIdAndActiveTrue(Integer id);

    Page<PaymentModel> findByActiveTrue(Pageable pageable);

    Page<PaymentModel> findByActiveTrueAndPaymentDateTimeGreaterThanEqualAndPaymentDateTimeLessThan(
            LocalDateTime start, LocalDateTime end, Pageable pageable);

    List<PaymentModel> findByActiveTrueAndPaymentDateTimeGreaterThanEqualAndPaymentDateTimeLessThanOrderByPaymentDateTimeAsc(
            LocalDateTime start, LocalDateTime end);
}
