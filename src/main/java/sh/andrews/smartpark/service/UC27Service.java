package sh.andrews.smartpark.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.CheckoutRequestDTO;
import sh.andrews.smartpark.dto.response.CheckoutResponseDTO;
import sh.andrews.smartpark.dto.response.TicketPriceSimulationResponseDTO;
import sh.andrews.smartpark.exception.BusinessRuleException;
import sh.andrews.smartpark.exception.ConflictException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.PaymentModel;
import sh.andrews.smartpark.model.TicketModel;
import sh.andrews.smartpark.repository.PaymentRepository;
import sh.andrews.smartpark.repository.TicketRepository;
import sh.andrews.smartpark.service.UC17Service;

@Service
public class UC27Service {

    private final TicketRepository ticketRepository;
    private final PaymentRepository paymentRepository;
    private final UC17Service uc17Service;

    public UC27Service(TicketRepository ticketRepository,
            PaymentRepository paymentRepository,
            UC17Service uc17Service) {
        this.ticketRepository = ticketRepository;
        this.paymentRepository = paymentRepository;
        this.uc17Service = uc17Service;
    }

    @Transactional
    public CheckoutResponseDTO checkout(Integer id, CheckoutRequestDTO request) {
        TicketModel ticket = ticketRepository.findActiveForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket " + id + " não encontrado."));

        LocalDateTime exitTime = request.getDataHoraSaida();
        PaymentModel existingPayment = paymentRepository.findByTicket_TicketId(id).orElse(null);

        if (existingPayment != null) {
            boolean sameExit = ticket.getExitTime() != null
                    && ticket.getExitTime().equals(exitTime)
                    && existingPayment.getPaymentDateTime().equals(exitTime);
            boolean sameAmount = existingPayment.getAmount()
                    .compareTo(request.getValorPago()) == 0;

            if (Boolean.TRUE.equals(existingPayment.getActive())
                    && ticket.getExitTime() != null
                    && sameExit
                    && sameAmount) {
                return new CheckoutResponseDTO(id, existingPayment.getPaymentId(),
                        ticket.getExitTime(), existingPayment.getAmount());
            }

            throw new ConflictException(
                    "Já existe um pagamento para este ticket com dados diferentes.");
        }

        if (ticket.getExitTime() != null) {
            throw new BusinessRuleException("Ticket já está encerrado.");
        }

        TicketPriceSimulationResponseDTO calculation =
                uc17Service.calculateFor(ticket, exitTime);

        if (request.getValorPago().compareTo(calculation.getValorDevido()) != 0) {
            throw new BusinessRuleException(
                    "O valor pago deve ser exatamente igual ao valor devido.");
        }

        PaymentModel payment = new PaymentModel();
        payment.setTicket(ticket);
        payment.setAmount(request.getValorPago());
        payment.setPaymentDateTime(exitTime);
        payment.setActive(true);
        PaymentModel savedPayment = paymentRepository.save(payment);

        ticket.setExitTime(exitTime);
        ticketRepository.save(ticket);

        return new CheckoutResponseDTO(id, savedPayment.getPaymentId(),
                exitTime, request.getValorPago());
    }
}
