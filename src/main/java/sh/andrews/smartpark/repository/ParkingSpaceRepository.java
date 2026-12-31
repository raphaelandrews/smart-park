package sh.andrews.smartpark.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import sh.andrews.smartpark.model.ParkingSpaceModel;
import sh.andrews.smartpark.model.ParkingSpaceTypeModel;

@Repository
public interface ParkingSpaceRepository extends JpaRepository<ParkingSpaceModel, Integer> {
    boolean existsByCode(String code);

    Optional<ParkingSpaceModel> findByCode(String code);

    Optional<ParkingSpaceModel> findByParkingSpaceIdAndActiveTrue(Integer id);

    List<ParkingSpaceModel> findByTypeAndActiveTrueOrderByCodeAscParkingSpaceIdAsc(ParkingSpaceTypeModel type);

    List<ParkingSpaceModel> findByBlockedTrueAndActiveTrue();

    Page<ParkingSpaceModel> findByActiveTrue(Pageable pageable);

    Page<ParkingSpaceModel> findByActiveTrueAndType_ParkingSpaceTypeId(Integer parkingSpaceTypeId,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ParkingSpaceModel s WHERE s.parkingSpaceId = :id AND s.active = true")
    Optional<ParkingSpaceModel> findActiveForUpdate(@Param("id") Integer id);
}
