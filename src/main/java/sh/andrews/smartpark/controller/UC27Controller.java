package sh.andrews.smartpark.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.CheckoutRequestDTO;
import sh.andrews.smartpark.dto.response.CheckoutResponseDTO;
import sh.andrews.smartpark.service.UC27Service;

@RestController
@RequestMapping("/usecases/uc27")
public class UC27Controller {

    private final UC27Service service;

    public UC27Controller(UC27Service service) {
        this.service = service;
    }

    @PostMapping("/tickets/{id}/checkout")
    public CheckoutResponseDTO checkout(@PathVariable Integer id,
            @RequestBody @Valid CheckoutRequestDTO request) {
        return service.checkout(id, request);
    }
}
