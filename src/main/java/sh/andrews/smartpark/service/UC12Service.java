package sh.andrews.smartpark.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.PaymentRequestDTO;
import sh.andrews.smartpark.dto.request.TicketRequestDTO;
import sh.andrews.smartpark.dto.response.PaymentResponseDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.exception.BusinessRuleException;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.PaymentModel;
import sh.andrews.smartpark.model.TicketModel;
import sh.andrews.smartpark.repository.PaymentRepository;
import sh.andrews.smartpark.repository.TicketRepository;
import sh.andrews.smartpark.service.PaymentService;
import sh.andrews.smartpark.service.TicketEntrySupportService;
import sh.andrews.smartpark.service.TicketService;

@Service
public class UC12Service {

    private final TicketService ticketService;
    private final PaymentService paymentService;
    private final TicketRepository ticketRepository;
    private final PaymentRepository paymentRepository;
    private final TicketEntrySupportService support;

    public UC12Service(TicketService ticketService,
            PaymentService paymentService,
            TicketRepository ticketRepository,
            PaymentRepository paymentRepository,
            TicketEntrySupportService support) {
        this.ticketService = ticketService;
        this.paymentService = paymentService;
        this.ticketRepository = ticketRepository;
        this.paymentRepository = paymentRepository;
        this.support = support;
    }

    @Transactional
    public TicketResponseDTO createTicket(TicketRequestDTO request) {
        LocalDateTime entryTime = request.getDataHoraEntrada() == null
                ? support.now()
                : request.getDataHoraEntrada();
        request.setDataHoraEntrada(entryTime);

        if (request.getDataHoraSaida() != null
                && request.getDataHoraSaida().isBefore(entryTime)) {
            throw new BusinessRuleException(
                    "A saída do ticket não pode ser anterior à entrada.");
        }

        return ticketService.register(request);
    }

    @Transactional
    public TicketResponseDTO updateTicket(Integer id, TicketRequestDTO request) {
        TicketModel ticket = ticketRepository.findByTicketIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket " + id + " não encontrado."));

        LocalDateTime entryTime = request.getDataHoraEntrada() == null
                ? ticket.getEntryTime()
                : request.getDataHoraEntrada();
        LocalDateTime exitTime = request.getDataHoraSaida();

        if (exitTime != null && exitTime.isBefore(entryTime)) {
            throw new BusinessRuleException(
                    "A saída do ticket não pode ser anterior à entrada.");
        }

        PaymentModel payment = paymentRepository.findByTicket_TicketIdAndActiveTrue(id).orElse(null);
        if (payment != null && payment.getPaymentDateTime().isBefore(entryTime)) {
            throw new BusinessRuleException(
                    "O pagamento não pode ser anterior à entrada do ticket.");
        }
        if (payment != null && exitTime != null
                && payment.getPaymentDateTime().isAfter(exitTime)) {
            throw new BusinessRuleException(
                    "O pagamento não pode ser posterior à saída do ticket.");
        }

        return ticketService.update(id, request);
    }

    @Transactional
    public PaymentResponseDTO createPayment(PaymentRequestDTO request) {
        if (request.getTicketID() == null) {
            throw new InvalidRequestException("O ticket é obrigatório.");
        }

        TicketModel ticket = ticketRepository.findByTicketIdAndActiveTrue(request.getTicketID())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket " + request.getTicketID() + " não encontrado."));

        LocalDateTime paymentDateTime = request.getDataHoraPagamento() == null
                ? support.now()
                : request.getDataHoraPagamento();
        request.setDataHoraPagamento(paymentDateTime);

        validatePaymentTime(ticket, paymentDateTime);

        return paymentService.register(request);
    }

    @Transactional
    public PaymentResponseDTO updatePayment(Integer id, PaymentRequestDTO request) {
        PaymentModel payment = paymentRepository.findByPaymentIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pagamento " + id + " não encontrado."));

        TicketModel ticket = payment.getTicket();
        if (request.getTicketID() != null) {
            ticket = ticketRepository.findByTicketIdAndActiveTrue(request.getTicketID())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Ticket " + request.getTicketID() + " não encontrado."));
        }

        LocalDateTime paymentDateTime = request.getDataHoraPagamento() == null
                ? payment.getPaymentDateTime()
                : request.getDataHoraPagamento();

        validatePaymentTime(ticket, paymentDateTime);

        return paymentService.update(id, request);
    }

    private void validatePaymentTime(TicketModel ticket, LocalDateTime paymentDateTime) {
        if (paymentDateTime.isBefore(ticket.getEntryTime())) {
            throw new BusinessRuleException(
                    "O pagamento não pode ser anterior à entrada do ticket.");
        }
        if (ticket.getExitTime() != null
                && paymentDateTime.isAfter(ticket.getExitTime())) {
            throw new BusinessRuleException(
                    "O pagamento não pode ser posterior à saída do ticket.");
        }
    }
}
