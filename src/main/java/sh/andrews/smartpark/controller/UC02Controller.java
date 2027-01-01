package sh.andrews.smartpark.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.ParkingSpaceResponseDTO;
import sh.andrews.smartpark.service.UC02Service;

@RestController
@RequestMapping("/usecases/uc02")
public class UC02Controller {

    private final UC02Service service;

    public UC02Controller(UC02Service service) {
        this.service = service;
    }

    @GetMapping("/vagas/por-tipo/{tipoVagaID}")
    public Page<ParkingSpaceResponseDTO> find(@PathVariable("tipoVagaID") Integer parkingSpaceTypeId,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return service.find(parkingSpaceTypeId, pageable);
    }
}
