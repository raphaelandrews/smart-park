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
import sh.andrews.smartpark.model.VehicleModel;
import sh.andrews.smartpark.model.VehicleType;

@Repository
public interface VehicleRepository extends JpaRepository<VehicleModel, Integer> {
    boolean existsByLicensePlate(String licensePlate);

    Optional<VehicleModel> findByLicensePlate(String licensePlate);

    Optional<VehicleModel> findByLicensePlateAndActiveTrue(String licensePlate);

    Optional<VehicleModel> findByVehicleIdAndActiveTrue(Integer id);

    List<VehicleModel> findByTypeAndActiveTrueOrderByModelAsc(VehicleType type);

    List<VehicleModel> findByModelContainingIgnoreCase(String fragment);

    @Query("""
        SELECT v
          FROM VehicleModel v
         WHERE v.active = true
           AND LOWER(v.model) LIKE LOWER(CONCAT('%', :fragment, '%')) ESCAPE '!'
        """)
    Page<VehicleModel> searchActiveByModel(@Param("fragment") String fragment, Pageable pageable);

    @Query("""
        SELECT v.type AS vehicleType, COUNT(v) AS total
          FROM VehicleModel v
         WHERE v.active = true
         GROUP BY v.type
        """)
    List<TotalByType> totalByVehicleType();

    Page<VehicleModel> findByActiveTrue(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM VehicleModel v WHERE v.vehicleId = :id AND v.active = true")
    Optional<VehicleModel> findActiveForUpdate(@Param("id") Integer id);
}
