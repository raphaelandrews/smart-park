package sh.andrews.smartpark.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.TicketExitRequestDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC18Service;

@RestController
@RequestMapping("/usecases/uc18")
public class UC18Controller {

    private final UC18Service service;

    public UC18Controller(UC18Service service) {
        this.service = service;
    }

    @PostMapping("/tickets/{id}/saida")
    public TicketResponseDTO autorizarSaida(@PathVariable Integer id,
            @RequestBody @Valid TicketExitRequestDTO request) {
        return service.autorizarSaida(id, request);
    }
}
