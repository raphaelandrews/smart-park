package sh.andrews.smartpark.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import sh.andrews.smartpark.model.VehicleModel;
import sh.andrews.smartpark.model.VehicleType;

@Getter
@AllArgsConstructor
@ToString
public class VehicleResponseDTO {

    private Integer veiculoID;
    private String placa;
    private String modelo;
    private String cor;
    private VehicleType tipo;
    private LocalDateTime dataCadastro;

    public static VehicleResponseDTO fromEntity(VehicleModel vehicle) {
        return new VehicleResponseDTO(vehicle.getVehicleId(), vehicle.getLicensePlate(),
                vehicle.getModel(), vehicle.getColor(), vehicle.getType(),
                vehicle.getRegistrationDate());
    }
}
