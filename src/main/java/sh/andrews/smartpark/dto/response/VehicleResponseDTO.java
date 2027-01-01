package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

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

    @JsonProperty("veiculoID")
    private Integer vehicleId;
    @JsonProperty("placa")
    private String licensePlate;
    @JsonProperty("modelo")
    private String model;
    @JsonProperty("cor")
    private String color;
    @JsonProperty("tipo")
    private VehicleType type;
    @JsonProperty("dataCadastro")
    private LocalDateTime registrationDate;

    public static VehicleResponseDTO fromEntity(VehicleModel vehicle) {
        return new VehicleResponseDTO(vehicle.getVehicleId(), vehicle.getLicensePlate(),
                vehicle.getModel(), vehicle.getColor(), vehicle.getType(),
                vehicle.getRegistrationDate());
    }
}
