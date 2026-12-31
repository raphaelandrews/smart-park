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
import sh.andrews.smartpark.model.ParkingSpaceTypeModel;

@Repository
public interface ParkingSpaceTypeRepository extends JpaRepository<ParkingSpaceTypeModel, Integer> {
    boolean existsByName(String name);

    boolean existsByNameAndParkingSpaceTypeIdNot(String name, Integer parkingSpaceTypeId);

    Optional<ParkingSpaceTypeModel> findByName(String name);

    Optional<ParkingSpaceTypeModel> findByParkingSpaceTypeIdAndActiveTrue(Integer id);

    List<ParkingSpaceTypeModel> findByActiveTrueOrderByNameAsc();

    List<ParkingSpaceTypeModel> findByRequiresCredentialAndActiveTrue(Boolean requiresCredential);

    Page<ParkingSpaceTypeModel> findByActiveTrue(Pageable pageable);

    Page<ParkingSpaceTypeModel> findByActiveTrueAndRequiresCredential(Boolean requiresCredential,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM ParkingSpaceTypeModel t WHERE t.parkingSpaceTypeId = :id AND t.active = true")
    Optional<ParkingSpaceTypeModel> findActiveForUpdate(@Param("id") Integer id);
}
