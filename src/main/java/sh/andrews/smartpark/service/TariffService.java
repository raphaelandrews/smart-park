package sh.andrews.smartpark.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.TariffRequestDTO;
import sh.andrews.smartpark.dto.request.TariffUpdateRequestDTO;
import sh.andrews.smartpark.dto.response.TariffResponseDTO;
import sh.andrews.smartpark.exception.DuplicateResourceException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.TariffModel;
import sh.andrews.smartpark.repository.TariffRepository;

@Service
public class TariffService {

    private final TariffRepository tariffRepository;

    public TariffService(TariffRepository repository) {
        this.tariffRepository = repository;
    }

    @Transactional
    public TariffResponseDTO register(TariffRequestDTO request) {
        if (tariffRepository.existsByDescription(request.getDescription())) {
            throw new DuplicateResourceException("tarifa", "descrição", request.getDescription());
        }

        TariffModel saved = tariffRepository.save(request.toEntity());
        return TariffResponseDTO.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public TariffResponseDTO findById(Integer id) {
        return TariffResponseDTO.fromEntity(findActiveEntity(id));
    }

    @Transactional(readOnly = true)
    public Page<TariffResponseDTO> findAll(Pageable pageable) {
        return tariffRepository.findByActiveTrue(pageable)
                .map(TariffResponseDTO::fromEntity);
    }

    @Transactional
    public TariffResponseDTO update(Integer id, TariffUpdateRequestDTO request) {
        TariffModel tariff = findActiveEntity(id);

        if (!tariff.getDescription().equals(request.getDescription())
                && tariffRepository.existsByDescription(request.getDescription())) {
            throw new DuplicateResourceException("tarifa", "descrição", request.getDescription());
        }

        tariff.setDescription(request.getDescription());
        tariff.setFirstHourRate(request.getFirstHourRate());
        tariff.setAdditionalHourRate(request.getAdditionalHourRate());
        tariff.setToleranceMinutes(request.getToleranceMinutes());
        tariff.setVehicleType(request.getVehicleType());
        return TariffResponseDTO.fromEntity(tariff);
    }

    @Transactional
    public void deactivate(Integer id) {
        TariffModel tariff = findActiveEntity(id);
        tariff.setActive(false);
    }

    private TariffModel findActiveEntity(Integer id) {
        return tariffRepository.findByTariffIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tarifa " + id + " não encontrada."));
    }
}
