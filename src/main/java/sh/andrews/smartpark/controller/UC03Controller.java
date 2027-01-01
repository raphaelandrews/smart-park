package sh.andrews.smartpark.controller;

import java.math.BigDecimal;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.TariffResponseDTO;
import sh.andrews.smartpark.service.UC03Service;

@RestController
@RequestMapping("/usecases/uc03")
public class UC03Controller {

    private final UC03Service service;

    public UC03Controller(UC03Service service) {
        this.service = service;
    }

    @GetMapping("/tarifas/por-valor")
    public Page<TariffResponseDTO> find(@RequestParam("minimo") BigDecimal minimum,
            @RequestParam("maximo") BigDecimal maximum,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return service.find(minimum, maximum, pageable);
    }
}
