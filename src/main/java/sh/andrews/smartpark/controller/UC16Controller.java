package sh.andrews.smartpark.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.TicketSummaryResponseDTO;
import sh.andrews.smartpark.service.UC16Service;

@RestController
@RequestMapping("/usecases/uc16")
public class UC16Controller {

    private final UC16Service service;

    public UC16Controller(UC16Service service) {
        this.service = service;
    }

    @GetMapping("/tickets/{id}/resumo")
    public TicketSummaryResponseDTO consultar(@PathVariable Integer id) {
        return service.consultar(id);
    }
}
