package sh.andrews.smartpark.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.repository.TicketRepository;

@Service
public class UC04Service {

    private final TicketRepository repository;

    public UC04Service(TicketRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public TicketResponseDTO consultar(UUID token) {
        return repository.findByQrCodeTokenAndActiveTrue(token)
                .map(TicketResponseDTO::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket não encontrado para o token informado."));
    }
}
