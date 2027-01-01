package sh.andrews.smartpark.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.VehicleRequestDTO;
import sh.andrews.smartpark.dto.request.VehicleUpdateRequestDTO;
import sh.andrews.smartpark.dto.response.VehicleResponseDTO;
import sh.andrews.smartpark.exception.LicensePlateAlreadyRegisteredException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.VehicleModel;
import sh.andrews.smartpark.repository.VehicleRepository;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository repository) {
        this.vehicleRepository = repository;
    }

    @Transactional
    public VehicleResponseDTO register(VehicleRequestDTO request) {
        if (vehicleRepository.existsByLicensePlate(request.getLicensePlate())) {
            throw new LicensePlateAlreadyRegisteredException(request.getLicensePlate());
        }

        VehicleModel saved = vehicleRepository.save(request.toEntity());
        return VehicleResponseDTO.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public VehicleResponseDTO findById(Integer id) {
        return VehicleResponseDTO.fromEntity(findActiveEntity(id));
    }

    @Transactional(readOnly = true)
    public Page<VehicleResponseDTO> findAll(Pageable pageable) {
        return vehicleRepository.findByActiveTrue(pageable)
                .map(VehicleResponseDTO::fromEntity);
    }

    @Transactional
    public VehicleResponseDTO update(Integer id, VehicleUpdateRequestDTO request) {
        VehicleModel vehicle = findActiveEntity(id);
        vehicle.setModel(request.getModel());
        vehicle.setColor(request.getColor());
        vehicle.setType(request.getType());
        return VehicleResponseDTO.fromEntity(vehicle);
    }

    @Transactional
    public void deactivate(Integer id) {
        VehicleModel vehicle = findActiveEntity(id);
        vehicle.setActive(false);
    }

    private VehicleModel findActiveEntity(Integer id) {
        return vehicleRepository.findByVehicleIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Veículo " + id + " não encontrado."));
    }
}
