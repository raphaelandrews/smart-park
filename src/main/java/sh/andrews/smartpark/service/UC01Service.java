package sh.andrews.smartpark.service;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.VehicleResponseDTO;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.repository.VehicleRepository;

@Service
public class UC01Service {

    private final VehicleRepository repository;

    public UC01Service(VehicleRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public VehicleResponseDTO find(String licensePlate) {
        String normalized = licensePlate.toUpperCase(Locale.ROOT).replace("-", "").trim();

        if (!normalized.matches("[A-Z]{3}[0-9][A-Z0-9][0-9]{2}")) {
            throw new InvalidRequestException("Placa inválida (ABC1234 ou ABC1D23).");
        }

        return repository.findByLicensePlateAndActiveTrue(normalized)
                .map(VehicleResponseDTO::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Veículo não encontrado pela placa."));
    }
}
