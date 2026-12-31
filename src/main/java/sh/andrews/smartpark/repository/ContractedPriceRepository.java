package sh.andrews.smartpark.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sh.andrews.smartpark.model.ContractedPriceModel;

@Repository
public interface ContractedPriceRepository extends JpaRepository<ContractedPriceModel, Integer> {
}
