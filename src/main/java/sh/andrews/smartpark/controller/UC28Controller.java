package sh.andrews.smartpark.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.AutomaticEntryRequestDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC28Service;

@RestController
@RequestMapping("/usecases/uc28")
public class UC28Controller {

    private final UC28Service service;

    public UC28Controller(UC28Service service) {
        this.service = service;
    }

    @PostMapping("/tickets/entrada-automatica")
    public ResponseEntity<TicketResponseDTO> entradaAutomatica(
            @RequestBody @Valid AutomaticEntryRequestDTO request) {
        TicketResponseDTO created = service.entradaAutomatica(request);
        return ResponseEntity
                .created(URI.create("/usecases/uc28/tickets/" + created.getTicketID()))
                .body(created);
    }
}
