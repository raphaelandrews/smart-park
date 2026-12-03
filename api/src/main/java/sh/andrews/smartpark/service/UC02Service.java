package sh.andrews.smartpark.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.ParkingSpaceResponseDTO;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.repository.ParkingSpaceRepository;
import sh.andrews.smartpark.repository.ParkingSpaceTypeRepository;

@Service
public class UC02Service {

  private final ParkingSpaceRepository parkingSpaceRepository;
  private final ParkingSpaceTypeRepository parkingSpaceTypeRepository;

  public UC02Service(ParkingSpaceRepository parkingSpaceRepository,
      ParkingSpaceTypeRepository parkingSpaceTypeRepository) {
    this.parkingSpaceRepository = parkingSpaceRepository;
    this.parkingSpaceTypeRepository = parkingSpaceTypeRepository;
  }

  @Transactional(readOnly = true)
  public Page<ParkingSpaceResponseDTO> findByType(Long typeId, Pageable pageable) {
    parkingSpaceTypeRepository.findByIdAndActiveTrue(typeId)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Tipo de vaga inexistente ou inativo."));

    Pageable order = PageRequest.of(
        pageable.getPageNumber(),
        pageable.getPageSize(),
        Sort.by("code", "id"));

    return parkingSpaceRepository.findByActiveTrueAndType_Id(typeId, order)
        .map(ParkingSpaceResponseDTO::fromEntity);
  }
}
