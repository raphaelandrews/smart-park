package sh.andrews.smartpark.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.PaymentRequestDTO;
import sh.andrews.smartpark.dto.response.PaymentResponseDTO;
import sh.andrews.smartpark.exception.DuplicateResourceException;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.PaymentModel;
import sh.andrews.smartpark.model.TicketModel;
import sh.andrews.smartpark.repository.PaymentRepository;
import sh.andrews.smartpark.repository.TicketRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final TicketRepository ticketRepository;
    private final Clock clock;

    public PaymentService(PaymentRepository paymentRepository,
            TicketRepository ticketRepository,
            Clock clock) {
        this.paymentRepository = paymentRepository;
        this.ticketRepository = ticketRepository;
        this.clock = clock;
    }

    @Transactional
    public PaymentResponseDTO register(PaymentRequestDTO request) {
        if (request.getTicketID() == null) {
            throw new InvalidRequestException("O ticket é obrigatório.");
        }
        if (request.getValor() == null) {
            throw new InvalidRequestException("O valor do pagamento é obrigatório.");
        }

        TicketModel ticket = findActiveTicket(request.getTicketID());
        if (paymentRepository.existsByTicket_TicketId(ticket.getTicketId())) {
            throw new DuplicateResourceException("pagamento", "ticket", ticket.getTicketId());
        }

        if (request.getDataHoraPagamento() == null) {
            request.setDataHoraPagamento(LocalDateTime.now(clock).withNano(0));
        }

        PaymentModel saved = paymentRepository.save(request.toEntity(ticket));
        return PaymentResponseDTO.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public PaymentResponseDTO findById(Integer id) {
        return PaymentResponseDTO.fromEntity(findActiveEntity(id));
    }

    @Transactional(readOnly = true)
    public Page<PaymentResponseDTO> findAll(Pageable pageable) {
        return paymentRepository.findByActiveTrue(pageable)
                .map(PaymentResponseDTO::fromEntity);
    }

    @Transactional
    public PaymentResponseDTO update(Integer id, PaymentRequestDTO request) {
        PaymentModel payment = findActiveEntity(id);

        TicketModel ticket = payment.getTicket();
        if (request.getTicketID() != null) {
            ticket = findActiveTicket(request.getTicketID());
        }

        if (!payment.getTicket().getTicketId().equals(ticket.getTicketId())
                && paymentRepository.existsByTicket_TicketId(ticket.getTicketId())) {
            throw new DuplicateResourceException("pagamento", "ticket", ticket.getTicketId());
        }

        BigDecimal amount = request.getValor() != null
                ? request.getValor()
                : payment.getAmount();
        LocalDateTime dateTime = request.getDataHoraPagamento() != null
                ? request.getDataHoraPagamento()
                : payment.getPaymentDateTime();

        payment.setTicket(ticket);
        payment.setAmount(amount);
        payment.setPaymentDateTime(dateTime);
        return PaymentResponseDTO.fromEntity(paymentRepository.save(payment));
    }

    @Transactional
    public void deactivate(Integer id) {
        PaymentModel payment = findActiveEntity(id);
        payment.setActive(false);
    }

    private PaymentModel findActiveEntity(Integer id) {
        return paymentRepository.findByPaymentIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pagamento " + id + " não encontrado."));
    }

    private TicketModel findActiveTicket(Integer id) {
        return ticketRepository.findByTicketIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket " + id + " não encontrado."));
    }
}
