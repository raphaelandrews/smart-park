package sh.andrews.smartpark.controller;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.request.ParkingSpaceBlockRequestDTO;
import sh.andrews.smartpark.dto.response.ParkingSpaceResponseDTO;
import sh.andrews.smartpark.service.UC09Service;

@RestController
@RequestMapping("/usecases/uc09")
public class UC09Controller {

    private final UC09Service service;

    public UC09Controller(UC09Service service) {
        this.service = service;
    }

    @PatchMapping("/vagas/{id}/bloqueio")
    public ParkingSpaceResponseDTO updateBlock(@PathVariable Integer id,
            @RequestBody ParkingSpaceBlockRequestDTO request) {
        return service.updateBlock(id, request);
    }
}
