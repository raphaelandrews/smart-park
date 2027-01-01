package sh.andrews.smartpark.controller;

import java.time.LocalDate;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.DailyPaymentSummaryResponseDTO;
import sh.andrews.smartpark.service.UC25Service;

@RestController
@RequestMapping("/usecases/uc25")
public class UC25Controller {

    private final UC25Service service;

    public UC25Controller(UC25Service service) {
        this.service = service;
    }

    @GetMapping("/pagamentos/resumo-diario")
    public DailyPaymentSummaryResponseDTO find(@RequestParam("dataInicial") LocalDate initialDate,
            @RequestParam("dataFinal") LocalDate finalDate) {
        return service.find(initialDate, finalDate);
    }
}
