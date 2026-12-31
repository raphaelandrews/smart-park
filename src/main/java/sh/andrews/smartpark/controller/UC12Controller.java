package sh.andrews.smartpark.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.PaymentRequestDTO;
import sh.andrews.smartpark.dto.request.TicketRequestDTO;
import sh.andrews.smartpark.dto.response.PaymentResponseDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC12Service;

@RestController
@RequestMapping("/usecases/uc12")
public class UC12Controller {

    private final UC12Service service;

    public UC12Controller(UC12Service service) {
        this.service = service;
    }

    @PostMapping("/tickets")
    public ResponseEntity<TicketResponseDTO> createTicket(
            @RequestBody @Valid TicketRequestDTO request) {
        TicketResponseDTO created = service.createTicket(request);
        return ResponseEntity
                .created(URI.create("/usecases/uc12/tickets/" + created.getTicketID()))
                .body(created);
    }

    @PutMapping("/tickets/{id}")
    public TicketResponseDTO updateTicket(@PathVariable Integer id,
            @RequestBody @Valid TicketRequestDTO request) {
        return service.updateTicket(id, request);
    }

    @PostMapping("/pagamentos")
    public ResponseEntity<PaymentResponseDTO> createPayment(
            @RequestBody @Valid PaymentRequestDTO request) {
        PaymentResponseDTO created = service.createPayment(request);
        return ResponseEntity
                .created(URI.create("/usecases/uc12/pagamentos/" + created.getPagamentoID()))
                .body(created);
    }

    @PutMapping("/pagamentos/{id}")
    public PaymentResponseDTO updatePayment(@PathVariable Integer id,
            @RequestBody @Valid PaymentRequestDTO request) {
        return service.updatePayment(id, request);
    }
}
