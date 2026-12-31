package sh.andrews.smartpark.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.VehicleTypeTotalResponseDTO;
import sh.andrews.smartpark.service.UC13Service;

@RestController
@RequestMapping("/usecases/uc13")
public class UC13Controller {

    private final UC13Service service;

    public UC13Controller(UC13Service service) {
        this.service = service;
    }

    @GetMapping("/veiculos/totais-por-tipo")
    public List<VehicleTypeTotalResponseDTO> consultar() {
        return service.consultar();
    }
}
