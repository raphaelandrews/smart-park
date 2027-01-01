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

import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC10Service;

@RestController
@RequestMapping("/usecases/uc10")
public class UC10Controller {

    private final UC10Service service;

    public UC10Controller(UC10Service service) {
        this.service = service;
    }

    @GetMapping("/tickets/por-entrada")
    public Page<TicketResponseDTO> find(@RequestParam("inicio") LocalDateTime start,
            @RequestParam("fim") LocalDateTime end,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return service.find(start, end, pageable);
    }
}
