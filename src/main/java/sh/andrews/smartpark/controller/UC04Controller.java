package sh.andrews.smartpark.controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC04Service;

@RestController
@RequestMapping("/usecases/uc04")
public class UC04Controller {

    private final UC04Service service;

    public UC04Controller(UC04Service service) {
        this.service = service;
    }

    @GetMapping("/tickets/por-token/{token}")
    public TicketResponseDTO consultar(@PathVariable UUID token) {
        return service.consultar(token);
    }
}
