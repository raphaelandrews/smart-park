package sh.andrews.smartpark.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sh.andrews.smartpark.model.VehicleModel;
import sh.andrews.smartpark.model.VehicleType;

@Getter
@Setter
@NoArgsConstructor
public class VehicleRequestDTO {

    @NotBlank(message = "Placa é obrigatória")
    @Pattern(regexp = "[A-Z]{3}[0-9][A-Z0-9][0-9]{2}",
             message = "Placa inválida (ABC1234 ou ABC1D23)")
    @JsonProperty("placa")
    private String licensePlate;

    @NotBlank(message = "Modelo é obrigatório")
    @Size(max = 50, message = "Modelo deve ter no máximo 50 caracteres")
    @JsonProperty("modelo")
    private String model;

    @NotBlank(message = "Cor é obrigatória")
    @Size(max = 30, message = "Cor deve ter no máximo 30 caracteres")
    @JsonProperty("cor")
    private String color;

    @NotNull(message = "Tipo é obrigatório")
    @JsonProperty("tipo")
    private VehicleType type;

    public VehicleRequestDTO(String licensePlate, String model, String color, VehicleType type) {
        setLicensePlate(licensePlate);
        this.model = model;
        this.color = color;
        this.type = type;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = (licensePlate == null) ? null
                : licensePlate.toUpperCase().replace("-", "").trim();
    }

    public VehicleModel toEntity() {
        VehicleModel vehicle = new VehicleModel();
        vehicle.setLicensePlate(licensePlate);
        vehicle.setModel(model);
        vehicle.setColor(color);
        vehicle.setType(type);
        vehicle.setActive(true);
        return vehicle;
    }
}
