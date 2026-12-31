package sh.andrews.smartpark.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.ParkingSpaceAvailabilityResponseDTO;
import sh.andrews.smartpark.service.UC19Service;

@RestController
@RequestMapping("/usecases/uc19")
public class UC19Controller {

    private final UC19Service service;

    public UC19Controller(UC19Service service) {
        this.service = service;
    }

    @GetMapping("/tipos-vaga/{id}/disponibilidade")
    public ParkingSpaceAvailabilityResponseDTO consultar(@PathVariable Integer id) {
        return service.consultar(id);
    }
}
