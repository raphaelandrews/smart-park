package sh.andrews.smartpark.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.TicketPriceSimulationResponseDTO;
import sh.andrews.smartpark.service.UC17Service;

@RestController
@RequestMapping("/usecases/uc17")
public class UC17Controller {

    private final UC17Service service;

    public UC17Controller(UC17Service service) {
        this.service = service;
    }

    @GetMapping("/tickets/{id}/simulacao")
    public TicketPriceSimulationResponseDTO simulate(@PathVariable Integer id,
            @RequestParam("saida") String exitTimeText) {
        return service.simulate(id, exitTimeText);
    }
}
