package sh.andrews.smartpark.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.PaymentResponseDTO;
import sh.andrews.smartpark.service.UC05Service;

@RestController
@RequestMapping("/usecases/uc05")
public class UC05Controller {

    private final UC05Service service;

    public UC05Controller(UC05Service service) {
        this.service = service;
    }

    @GetMapping("/pagamentos/por-ticket/{ticketID}")
    public PaymentResponseDTO find(@PathVariable("ticketID") Integer ticketId) {
        return service.find(ticketId);
    }
}
