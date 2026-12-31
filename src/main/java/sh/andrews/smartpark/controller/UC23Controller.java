package sh.andrews.smartpark.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.TicketTransferRequestDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC23Service;

@RestController
@RequestMapping("/usecases/uc23")
public class UC23Controller {

    private final UC23Service service;

    public UC23Controller(UC23Service service) {
        this.service = service;
    }

    @PostMapping("/tickets/{id}/transferencia")
    public TicketResponseDTO transferir(@PathVariable Integer id,
            @RequestBody @Valid TicketTransferRequestDTO request) {
        return service.transferir(id, request);
    }
}
