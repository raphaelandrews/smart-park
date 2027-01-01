package sh.andrews.smartpark.controller;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.request.TicketParkingSpaceRequestDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC15Service;

@RestController
@RequestMapping("/usecases/uc15")
public class UC15Controller {

    private final UC15Service service;

    public UC15Controller(UC15Service service) {
        this.service = service;
    }

    @PatchMapping("/tickets/{id}/vaga")
    public TicketResponseDTO updateParkingSpace(@PathVariable Integer id,
            @RequestBody TicketParkingSpaceRequestDTO request) {
        return service.updateParkingSpace(id, request);
    }
}
