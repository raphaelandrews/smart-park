package sh.andrews.smartpark.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.VehicleResponseDTO;
import sh.andrews.smartpark.service.UC01Service;

@RestController
@RequestMapping("/usecases/uc01")
public class UC01Controller {

    private final UC01Service service;

    public UC01Controller(UC01Service service) {
        this.service = service;
    }

    @GetMapping("/veiculos/por-placa")
    public VehicleResponseDTO find(@RequestParam("placa") String licensePlate) {
        return service.find(licensePlate);
    }
}
