package sh.andrews.smartpark.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.ParkingSpaceTypeRequestDTO;
import sh.andrews.smartpark.dto.request.ParkingSpaceTypeUpdateRequestDTO;
import sh.andrews.smartpark.dto.response.ParkingSpaceTypeResponseDTO;
import sh.andrews.smartpark.exception.DuplicateResourceException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.ParkingSpaceTypeModel;
import sh.andrews.smartpark.repository.ParkingSpaceTypeRepository;

@Service
public class ParkingSpaceTypeService {

    private final ParkingSpaceTypeRepository repository;

    public ParkingSpaceTypeService(ParkingSpaceTypeRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ParkingSpaceTypeResponseDTO register(ParkingSpaceTypeRequestDTO request) {
        if (repository.existsByName(request.getName())) {
            throw new DuplicateResourceException("tipo de vaga", "nome", request.getName());
        }

        ParkingSpaceTypeModel saved = repository.save(request.toEntity());
        return ParkingSpaceTypeResponseDTO.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public ParkingSpaceTypeResponseDTO findById(Integer id) {
        return ParkingSpaceTypeResponseDTO.fromEntity(findActiveEntity(id));
    }

    @Transactional(readOnly = true)
    public Page<ParkingSpaceTypeResponseDTO> findAll(Pageable pageable) {
        return repository.findByActiveTrue(pageable)
                .map(ParkingSpaceTypeResponseDTO::fromEntity);
    }

    @Transactional
    public ParkingSpaceTypeResponseDTO update(Integer id, ParkingSpaceTypeUpdateRequestDTO request) {
        ParkingSpaceTypeModel type = findActiveEntity(id);

        if (repository.existsByNameAndParkingSpaceTypeIdNot(request.getName(), id)) {
            throw new DuplicateResourceException("tipo de vaga", "nome", request.getName());
        }

        type.setName(request.getName());
        type.setDescription(request.getDescription());
        type.setRequiresCredential(request.getRequiresCredential());
        return ParkingSpaceTypeResponseDTO.fromEntity(type);
    }

    @Transactional
    public void deactivate(Integer id) {
        ParkingSpaceTypeModel type = findActiveEntity(id);
        type.setActive(false);
    }

    private ParkingSpaceTypeModel findActiveEntity(Integer id) {
        return repository.findByParkingSpaceTypeIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tipo de vaga " + id + " não encontrado."));
    }
}
