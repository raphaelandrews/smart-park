package sh.andrews.smartpark.controller;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.TariffRequestDTO;
import sh.andrews.smartpark.dto.request.TariffUpdateRequestDTO;
import sh.andrews.smartpark.dto.response.TariffResponseDTO;
import sh.andrews.smartpark.service.TariffService;

@RestController
@RequestMapping("/tarifas")
public class TariffController {

    private final TariffService service;

    public TariffController(TariffService service) {
        this.service = service;
    }

    @GetMapping
    public Page<TariffResponseDTO> findAll(
            @ParameterObject
            @PageableDefault(size = 10, sort = "description") Pageable pageable) {
        return service.findAll(pageable);
    }

    @GetMapping("/{id}")
    public TariffResponseDTO findById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<TariffResponseDTO> create(@RequestBody @Valid TariffRequestDTO request) {
        TariffResponseDTO created = service.register(request);
        return ResponseEntity
                .created(URI.create("/tarifas/" + created.getTarifaID()))
                .body(created);
    }

    @PutMapping("/{id}")
    public TariffResponseDTO update(@PathVariable Integer id,
            @RequestBody @Valid TariffUpdateRequestDTO request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Integer id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
