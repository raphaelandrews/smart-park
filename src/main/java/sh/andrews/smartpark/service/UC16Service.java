package sh.andrews.smartpark.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.response.PaymentSummaryDTO;
import sh.andrews.smartpark.dto.response.TicketSummaryResponseDTO;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.PaymentModel;
import sh.andrews.smartpark.model.TicketModel;
import sh.andrews.smartpark.repository.PaymentRepository;
import sh.andrews.smartpark.repository.TicketRepository;

@Service
public class UC16Service {

    private final TicketRepository ticketRepository;
    private final PaymentRepository paymentRepository;

    public UC16Service(TicketRepository ticketRepository,
            PaymentRepository paymentRepository) {
        this.ticketRepository = ticketRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional(readOnly = true)
    public TicketSummaryResponseDTO consultar(Integer id) {
        TicketModel ticket = ticketRepository.findByTicketIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket " + id + " não encontrado."));

        PaymentModel payment = paymentRepository.findByTicket_TicketIdAndActiveTrue(id).orElse(null);
        PaymentSummaryDTO paymentSummary = payment == null
                ? null
                : PaymentSummaryDTO.fromEntity(payment);

        String spaceCode = ticket.getParkingSpace() == null
                ? null
                : ticket.getParkingSpace().getCode();

        return new TicketSummaryResponseDTO(ticket.getTicketId(),
                ticket.getVehicle().getLicensePlate(),
                ticket.getVehicle().getModel(),
                spaceCode,
                ticket.getTariff().getDescription(),
                ticket.getEntryTime(),
                ticket.getExitTime(),
                paymentSummary);
    }
}
