package sh.andrews.smartpark.controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.RenewAccessTokenRequestDTO;
import sh.andrews.smartpark.dto.response.AccessTokenResponseDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC26Service;

@RestController
@RequestMapping("/usecases/uc26")
public class UC26Controller {

    private final UC26Service service;

    public UC26Controller(UC26Service service) {
        this.service = service;
    }

    @PostMapping("/tickets/{id}/renovar-token")
    public AccessTokenResponseDTO renovarToken(@PathVariable Integer id,
            @RequestBody @Valid RenewAccessTokenRequestDTO request) {
        return service.renovarToken(id, request);
    }

    @GetMapping("/tickets/acesso/{token}")
    public TicketResponseDTO consultarAcesso(@PathVariable UUID token) {
        return service.consultarAcesso(token);
    }
}
