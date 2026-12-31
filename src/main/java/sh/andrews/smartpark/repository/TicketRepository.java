package sh.andrews.smartpark.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import sh.andrews.smartpark.model.TicketModel;

@Repository
public interface TicketRepository extends JpaRepository<TicketModel, Integer> {
    Optional<TicketModel> findByQrCodeTokenAndActiveTrue(UUID qrCodeToken);

    Optional<TicketModel> findByTicketIdAndActiveTrue(Integer id);

    boolean existsByVehicle_VehicleIdAndExitTimeIsNullAndActiveTrue(Integer vehicleId);

    boolean existsByVehicle_VehicleIdAndExitTimeIsNullAndActiveTrueAndTicketIdNot(Integer vehicleId, Integer ticketId);

    boolean existsByParkingSpace_ParkingSpaceIdAndExitTimeIsNullAndActiveTrue(Integer parkingSpaceId);

    boolean existsByParkingSpace_ParkingSpaceIdAndExitTimeIsNullAndActiveTrueAndTicketIdNot(Integer parkingSpaceId,
            Integer ticketId);

    boolean existsByTariff_TariffIdAndExitTimeIsNullAndActiveTrue(Integer tariffId);

    Page<TicketModel> findByActiveTrue(Pageable pageable);

    Page<TicketModel> findByActiveTrueAndEntryTimeGreaterThanEqualAndEntryTimeLessThan(LocalDateTime start,
            LocalDateTime end, Pageable pageable);

    Page<TicketModel> findByActiveTrueAndExitTimeIsNull(Pageable pageable);

    List<TicketModel> findByActiveTrueAndParkingSpaceIsNotNull();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TicketModel t WHERE t.ticketId = :id AND t.active = true")
    Optional<TicketModel> findActiveForUpdate(@Param("id") Integer id);
}
