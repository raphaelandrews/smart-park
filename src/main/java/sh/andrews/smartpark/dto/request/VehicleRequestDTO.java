package sh.andrews.smartpark.dto.request;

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
    private String placa;

    @NotBlank(message = "Modelo é obrigatório")
    @Size(max = 50, message = "Modelo deve ter no máximo 50 caracteres")
    private String modelo;

    @NotBlank(message = "Cor é obrigatória")
    @Size(max = 30, message = "Cor deve ter no máximo 30 caracteres")
    private String cor;

    @NotNull(message = "Tipo é obrigatório")
    private VehicleType tipo;

    public VehicleRequestDTO(String placa, String modelo, String cor, VehicleType tipo) {
        setPlaca(placa);
        this.modelo = modelo;
        this.cor = cor;
        this.tipo = tipo;
    }

    public void setPlaca(String placa) {
        this.placa = (placa == null) ? null
                : placa.toUpperCase().replace("-", "").trim();
    }

    public VehicleModel toEntity() {
        VehicleModel vehicle = new VehicleModel();
        vehicle.setLicensePlate(placa);
        vehicle.setModel(modelo);
        vehicle.setColor(cor);
        vehicle.setType(tipo);
        vehicle.setActive(true);
        return vehicle;
    }
}
