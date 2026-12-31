package sh.andrews.smartpark.repository;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import sh.andrews.smartpark.model.TariffModel;

@Repository
public interface TariffRepository extends JpaRepository<TariffModel, Integer> {
    boolean existsByDescription(String description);

    Optional<TariffModel> findByDescription(String description);

    Optional<TariffModel> findByTariffIdAndActiveTrue(Integer id);

    Page<TariffModel> findByActiveTrue(Pageable pageable);

    Page<TariffModel> findByActiveTrueAndFirstHourRateBetween(BigDecimal minimum, BigDecimal maximum,
            Pageable pageable);

    Page<TariffModel> findByActiveTrueAndToleranceMinutesBetween(Short minimum, Short maximum,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TariffModel t WHERE t.tariffId = :id AND t.active = true")
    Optional<TariffModel> findActiveForUpdate(@Param("id") Integer id);
}
