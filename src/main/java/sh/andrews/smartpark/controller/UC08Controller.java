package sh.andrews.smartpark.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.TariffResponseDTO;
import sh.andrews.smartpark.service.UC08Service;

@RestController
@RequestMapping("/usecases/uc08")
public class UC08Controller {

    private final UC08Service service;

    public UC08Controller(UC08Service service) {
        this.service = service;
    }

    @GetMapping("/tarifas/por-tolerancia")
    public Page<TariffResponseDTO> find(@RequestParam("minutosMin") Integer minimumMinutes,
            @RequestParam("minutosMax") Integer maximumMinutes,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return service.find(minimumMinutes, maximumMinutes, pageable);
    }
}
