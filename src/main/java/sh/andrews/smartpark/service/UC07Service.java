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
    public Page<VehicleResponseDTO> consultar(String trecho, Pageable pageable) {
        String normalizado = trecho.trim();

        if (normalizado.length() < 2 || normalizado.length() > 50) {
            throw new InvalidRequestException(
                    "O trecho do modelo deve ter entre 2 e 50 caracteres.");
        }

        String escapado = normalizado.replace("!", "!!");
        escapado = escapado.replace("%", "!%");
        escapado = escapado.replace("_", "!_");

        Pageable ordem = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("model", "vehicleId"));

        return repository.searchActiveByModel(escapado, ordem)
                .map(VehicleResponseDTO::fromEntity);
    }
}
