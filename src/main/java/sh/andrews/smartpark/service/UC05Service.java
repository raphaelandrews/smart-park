package sh.andrews.smartpark.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.PaymentResponseDTO;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.repository.PaymentRepository;
import sh.andrews.smartpark.repository.TicketRepository;

@Service
public class UC05Service {

    private final PaymentRepository paymentRepository;
    private final TicketRepository ticketRepository;

    public UC05Service(PaymentRepository paymentRepository,
            TicketRepository ticketRepository) {
        this.paymentRepository = paymentRepository;
        this.ticketRepository = ticketRepository;
    }

    @Transactional(readOnly = true)
    public PaymentResponseDTO find(Integer ticketId) {
        ticketRepository.findByTicketIdAndActiveTrue(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket " + ticketId + " não encontrado ou inativo."));

        return paymentRepository.findByTicket_TicketIdAndActiveTrue(ticketId)
                .map(PaymentResponseDTO::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pagamento não encontrado para o ticket " + ticketId + "."));
    }
}
