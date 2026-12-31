package sh.andrews.smartpark.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.TicketExitRequestDTO;
import sh.andrews.smartpark.dto.response.TicketPriceSimulationResponseDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.exception.BusinessRuleException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.PaymentModel;
import sh.andrews.smartpark.model.TicketModel;
import sh.andrews.smartpark.repository.PaymentRepository;
import sh.andrews.smartpark.repository.TicketRepository;
import sh.andrews.smartpark.service.UC17Service;

@Service
public class UC18Service {

    private final TicketRepository ticketRepository;
    private final PaymentRepository paymentRepository;
    private final UC17Service uc17Service;

    public UC18Service(TicketRepository ticketRepository,
            PaymentRepository paymentRepository,
            UC17Service uc17Service) {
        this.ticketRepository = ticketRepository;
        this.paymentRepository = paymentRepository;
        this.uc17Service = uc17Service;
    }

    @Transactional
    public TicketResponseDTO autorizarSaida(Integer id, TicketExitRequestDTO request) {
        TicketModel ticket = ticketRepository.findByTicketIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket " + id + " não encontrado."));

        if (ticket.getExitTime() != null) {
            throw new BusinessRuleException("Ticket já está encerrado.");
        }

        LocalDateTime exitTime = request.getDataHoraSaida();
        TicketPriceSimulationResponseDTO calculation = uc17Service.calculateFor(ticket, exitTime);

        PaymentModel payment = paymentRepository.findByTicket_TicketIdAndActiveTrue(id)
                .orElseThrow(() -> new BusinessRuleException(
                        "Não há pagamento ativo para o ticket."));

        if (payment.getPaymentDateTime().isBefore(ticket.getEntryTime())
                || payment.getPaymentDateTime().isAfter(exitTime)) {
            throw new BusinessRuleException(
                    "O pagamento deve ocorrer entre a entrada e a saída do ticket.");
        }

        BigDecimal amountDue = calculation.getValorDevido();
        if (payment.getAmount().compareTo(amountDue) < 0) {
            throw new BusinessRuleException(
                    "O valor pago é insuficiente para autorizar a saída.");
        }

        ticket.setExitTime(exitTime);
        return TicketResponseDTO.fromEntity(ticketRepository.save(ticket));
    }
}
