package sh.andrews.smartpark.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.TicketRequestDTO;
import sh.andrews.smartpark.dto.response.ContractedPriceResponseDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC21Service;

@RestController
@RequestMapping("/usecases/uc21")
public class UC21Controller {

    private final UC21Service service;

    public UC21Controller(UC21Service service) {
        this.service = service;
    }

    @PostMapping("/tickets")
    public ResponseEntity<TicketResponseDTO> createTicket(
            @RequestBody @Valid TicketRequestDTO request) {
        TicketResponseDTO created = service.createTicket(request);
        return ResponseEntity
                .created(URI.create("/usecases/uc21/tickets/" + created.getTicketId()))
                .body(created);
    }

    @GetMapping("/tickets/{id}/preco-contratado")
    public ContractedPriceResponseDTO findContractedPrice(@PathVariable Integer id) {
        return service.findContractedPrice(id);
    }
}
