package sh.andrews.smartpark.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.VehicleResponseDTO;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.repository.VehicleRepository;

@Service
public class UC07Service {

    private final VehicleRepository repository;

    public UC07Service(VehicleRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<VehicleResponseDTO> find(String fragment, Pageable pageable) {
        String normalized = fragment.trim();

        if (normalized.length() < 2 || normalized.length() > 50) {
            throw new InvalidRequestException(
                    "O trecho do modelo deve ter entre 2 e 50 caracteres.");
        }

        String escaped = normalized.replace("!", "!!");
        escaped = escaped.replace("%", "!%");
        escaped = escaped.replace("_", "!_");

        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("model", "vehicleId"));

        return repository.searchActiveByModel(escaped, ordem)
                .map(VehicleResponseDTO::fromEntity);
    }
}
