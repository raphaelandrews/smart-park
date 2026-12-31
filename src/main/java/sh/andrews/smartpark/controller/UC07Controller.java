package sh.andrews.smartpark.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.VehicleResponseDTO;
import sh.andrews.smartpark.service.UC07Service;

@RestController
@RequestMapping("/usecases/uc07")
public class UC07Controller {

    private final UC07Service service;

    public UC07Controller(UC07Service service) {
        this.service = service;
    }

    @GetMapping("/veiculos/por-modelo")
    public Page<VehicleResponseDTO> consultar(@RequestParam String trecho,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return service.consultar(trecho, pageable);
    }
}
