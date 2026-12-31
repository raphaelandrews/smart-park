package sh.andrews.smartpark.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC22Service;

@RestController
@RequestMapping("/usecases/uc22")
public class UC22Controller {

    private final UC22Service service;

    public UC22Controller(UC22Service service) {
        this.service = service;
    }

    @GetMapping("/tickets/em-aberto")
    public Page<TicketResponseDTO> consultar(
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return service.consultar(pageable);
    }
}
