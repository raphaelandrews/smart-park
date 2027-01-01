package sh.andrews.smartpark.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.TicketParkingSpaceRequestDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.exception.BusinessRuleException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.ParkingSpaceModel;
import sh.andrews.smartpark.model.TicketModel;
import sh.andrews.smartpark.repository.TicketRepository;
import sh.andrews.smartpark.service.TicketEntrySupportService;

@Service
public class UC15Service {

    private final TicketRepository ticketRepository;
    private final TicketEntrySupportService support;

    public UC15Service(TicketRepository ticketRepository,
            TicketEntrySupportService support) {
        this.ticketRepository = ticketRepository;
        this.support = support;
    }

    @Transactional
    public TicketResponseDTO updateParkingSpace(Integer id, TicketParkingSpaceRequestDTO request) {
        TicketModel ticket = ticketRepository.findActiveForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket " + id + " não encontrado."));

        if (ticket.getExitTime() != null) {
            throw new BusinessRuleException(
                    "Ticket encerrado não pode receber nem perder vaga.");
        }

        if (request.getParkingSpaceId() == null) {
            ticket.setParkingSpace(null);
            return TicketResponseDTO.fromEntity(ticketRepository.save(ticket));
        }

        ParkingSpaceModel space = support.lockActiveSpaceForAssignment(request.getParkingSpaceId());
        support.checkSpaceAvailableForOpenTicket(space, id, false);

        ticket.setParkingSpace(space);
        return TicketResponseDTO.fromEntity(ticketRepository.save(ticket));
    }
}
