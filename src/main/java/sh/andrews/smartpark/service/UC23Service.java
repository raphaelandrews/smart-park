package sh.andrews.smartpark.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.TicketTransferRequestDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.exception.BusinessRuleException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.ParkingSpaceModel;
import sh.andrews.smartpark.model.TicketModel;
import sh.andrews.smartpark.repository.TicketRepository;
import sh.andrews.smartpark.service.TicketEntrySupportService;

@Service
public class UC23Service {

    private final TicketRepository ticketRepository;
    private final TicketEntrySupportService support;

    public UC23Service(TicketRepository ticketRepository,
            TicketEntrySupportService support) {
        this.ticketRepository = ticketRepository;
        this.support = support;
    }

    @Transactional
    public TicketResponseDTO transfer(Integer id, TicketTransferRequestDTO request) {
        TicketModel ticket = ticketRepository.findActiveForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket " + id + " não encontrado."));

        if (ticket.getExitTime() != null) {
            throw new BusinessRuleException("Ticket encerrado não pode ser transferido.");
        }
        if (ticket.getParkingSpace() == null) {
            throw new BusinessRuleException("Ticket não possui vaga para transferência.");
        }

        ParkingSpaceModel destination = support
                .lockActiveSpaceForAssignment(request.getDestinationParkingSpaceId());

        if (destination.getParkingSpaceId()
                .equals(ticket.getParkingSpace().getParkingSpaceId())) {
            return TicketResponseDTO.fromEntity(ticket);
        }

        support.checkSpaceAvailableForOpenTicket(destination, id, false);

        ticket.setParkingSpace(destination);
        return TicketResponseDTO.fromEntity(ticketRepository.save(ticket));
    }
}
