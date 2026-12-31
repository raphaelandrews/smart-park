package sh.andrews.smartpark.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.TicketEntryRequestDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC24Service;

@RestController
@RequestMapping("/usecases/uc24")
public class UC24Controller {

    private final UC24Service service;

    public UC24Controller(UC24Service service) {
        this.service = service;
    }

    @PostMapping("/tickets/entrada")
    public ResponseEntity<TicketResponseDTO> registrarEntrada(
            @RequestBody @Valid TicketEntryRequestDTO request) {
        TicketResponseDTO created = service.registrarEntrada(request);
        return ResponseEntity
                .created(URI.create("/usecases/uc24/tickets/" + created.getTicketID()))
                .body(created);
    }
}
