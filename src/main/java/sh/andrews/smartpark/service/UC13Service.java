package sh.andrews.smartpark.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.VehicleTypeTotalResponseDTO;
import sh.andrews.smartpark.model.VehicleType;
import sh.andrews.smartpark.repository.TotalByType;
import sh.andrews.smartpark.repository.VehicleRepository;

@Service
public class UC13Service {

    private final VehicleRepository repository;

    public UC13Service(VehicleRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<VehicleTypeTotalResponseDTO> consultar() {
        Map<VehicleType, Long> totals = new HashMap<>();
        for (TotalByType row : repository.totalByVehicleType()) {
            totals.put(row.getVehicleType(), row.getTotal());
        }

        List<VehicleTypeTotalResponseDTO> response = new ArrayList<>();
        for (VehicleType type : VehicleType.values()) {
            response.add(new VehicleTypeTotalResponseDTO(type, totals.getOrDefault(type, 0L)));
        }
        return response;
    }
}
