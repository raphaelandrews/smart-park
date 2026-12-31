package sh.andrews.smartpark.controller;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.TicketRequestDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.TicketService;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    @GetMapping
    public Page<TicketResponseDTO> findAll(
            @ParameterObject
            @PageableDefault(size = 10, sort = "entryTime") Pageable pageable) {
        return service.findAll(pageable);
    }

    @GetMapping("/{id}")
    public TicketResponseDTO findById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<TicketResponseDTO> create(@RequestBody @Valid TicketRequestDTO request) {
        TicketResponseDTO created = service.register(request);
        return ResponseEntity
                .created(URI.create("/tickets/" + created.getTicketID()))
                .body(created);
    }

    @PutMapping("/{id}")
    public TicketResponseDTO update(@PathVariable Integer id,
            @RequestBody @Valid TicketRequestDTO request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Integer id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
