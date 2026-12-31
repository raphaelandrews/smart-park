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
    public Page<ParkingSpaceTypeResponseDTO> consultar(String exige, Pageable pageable) {
        if (!"true".equalsIgnoreCase(exige) && !"false".equalsIgnoreCase(exige)) {
            throw new InvalidRequestException(
                    "O parâmetro 'exige' aceita somente os valores true ou false.");
        }

        Boolean exigeCredencial = Boolean.parseBoolean(exige);

        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("name", "parkingSpaceTypeId"));

        return repository.findByActiveTrueAndRequiresCredential(exigeCredencial, ordem)
                .map(ParkingSpaceTypeResponseDTO::fromEntity);
    }
}
