package sh.andrews.smartpark.controller;

import java.time.LocalDateTime;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.PaymentResponseDTO;
import sh.andrews.smartpark.service.UC11Service;

@RestController
@RequestMapping("/usecases/uc11")
public class UC11Controller {

    private final UC11Service service;

    public UC11Controller(UC11Service service) {
        this.service = service;
    }

    @GetMapping("/pagamentos/por-periodo")
    public Page<PaymentResponseDTO> find(@RequestParam("inicio") LocalDateTime start,
            @RequestParam("fim") LocalDateTime end,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return service.find(start, end, pageable);
    }
}
