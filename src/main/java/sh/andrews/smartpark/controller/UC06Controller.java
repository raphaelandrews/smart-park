package sh.andrews.smartpark.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.ParkingSpaceTypeResponseDTO;
import sh.andrews.smartpark.service.UC06Service;

@RestController
@RequestMapping("/usecases/uc06")
public class UC06Controller {

    private final UC06Service service;

    public UC06Controller(UC06Service service) {
        this.service = service;
    }

    @GetMapping("/tipos-vaga/por-credencial")
    public Page<ParkingSpaceTypeResponseDTO> find(@RequestParam("exige") String requiresCredentialValue,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return service.find(requiresCredentialValue, pageable);
    }
}
