package sh.andrews.smartpark.controller;

import java.time.LocalDateTime;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.OccupancyReportResponseDTO;
import sh.andrews.smartpark.service.UC30Service;

@RestController
@RequestMapping("/usecases/uc30")
public class UC30Controller {

    private final UC30Service service;

    public UC30Controller(UC30Service service) {
        this.service = service;
    }

    @GetMapping("/relatorios/ocupacao")
    public OccupancyReportResponseDTO find(@RequestParam("inicio") LocalDateTime start,
            @RequestParam("fim") LocalDateTime end) {
        return service.find(start, end);
    }
}
