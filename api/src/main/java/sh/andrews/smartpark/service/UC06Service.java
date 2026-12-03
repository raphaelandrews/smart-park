package sh.andrews.smartpark.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.ParkingSpaceTypeResponseDTO;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.repository.ParkingSpaceTypeRepository;

@Service
public class UC06Service {

  private final ParkingSpaceTypeRepository repository;

  public UC06Service(ParkingSpaceTypeRepository repository) {
    this.repository = repository;
  }

  @Transactional(readOnly = true)
  public Page<ParkingSpaceTypeResponseDTO> findByCredentialRequirement(
      String requirement, Pageable pageable) {
    if (!"true".equalsIgnoreCase(requirement) && !"false".equalsIgnoreCase(requirement))
      throw new InvalidRequestException(
          "O parâmetro 'exige' aceita somente os valores true ou false.");

    Boolean requiresCredential = Boolean.parseBoolean(requirement);

    Pageable order = PageRequest.of(
        pageable.getPageNumber(),
        pageable.getPageSize(),
        Sort.by("name", "id"));

    return repository.findByActiveTrueAndRequiresCredential(requiresCredential, order)
        .map(ParkingSpaceTypeResponseDTO::fromEntity);
  }
}
