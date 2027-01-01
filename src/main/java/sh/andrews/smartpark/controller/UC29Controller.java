package sh.andrews.smartpark.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.DeactivateParkingSpaceTypeRequestDTO;
import sh.andrews.smartpark.dto.response.DeactivateParkingSpaceTypeResponseDTO;
import sh.andrews.smartpark.service.UC29Service;

@RestController
@RequestMapping("/usecases/uc29")
public class UC29Controller {

    private final UC29Service service;

    public UC29Controller(UC29Service service) {
        this.service = service;
    }

    @PostMapping("/tipos-vaga/{id}/desativacao")
    public DeactivateParkingSpaceTypeResponseDTO deactivate(@PathVariable Integer id,
            @RequestBody @Valid DeactivateParkingSpaceTypeRequestDTO request) {
        return service.deactivate(id, request);
    }
}
