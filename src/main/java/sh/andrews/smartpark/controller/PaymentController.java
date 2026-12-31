package sh.andrews.smartpark.controller;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.PaymentRequestDTO;
import sh.andrews.smartpark.dto.response.PaymentResponseDTO;
import sh.andrews.smartpark.service.PaymentService;

@RestController
@RequestMapping("/pagamentos")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @GetMapping
    public Page<PaymentResponseDTO> findAll(
            @ParameterObject
            @PageableDefault(size = 10, sort = "paymentDateTime") Pageable pageable) {
        return service.findAll(pageable);
    }

    @GetMapping("/{id}")
    public PaymentResponseDTO findById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<PaymentResponseDTO> create(@RequestBody @Valid PaymentRequestDTO request) {
        PaymentResponseDTO created = service.register(request);
        return ResponseEntity
                .created(URI.create("/pagamentos/" + created.getPagamentoID()))
                .body(created);
    }

    @PutMapping("/{id}")
    public PaymentResponseDTO update(@PathVariable Integer id,
            @RequestBody @Valid PaymentRequestDTO request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Integer id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
