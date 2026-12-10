package sh.andrews.smartpark.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.TicketParkingSpaceRequestDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.exception.BusinessRuleException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.entity.ParkingSpace;
import sh.andrews.smartpark.model.entity.Ticket;
import sh.andrews.smartpark.repository.ParkingSpaceRepository;
import sh.andrews.smartpark.repository.TicketRepository;

@Service
public class UC15Service {

  private final TicketRepository ticketRepository;
  private final ParkingSpaceRepository parkingSpaceRepository;

  public UC15Service(TicketRepository ticketRepository,
      ParkingSpaceRepository parkingSpaceRepository) {
    this.ticketRepository = ticketRepository;
    this.parkingSpaceRepository = parkingSpaceRepository;
  }

  @Transactional
  public TicketResponseDTO updateParkingSpace(Long id,
      TicketParkingSpaceRequestDTO request) {
    Ticket ticket = ticketRepository.findByIdAndActiveTrue(id)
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

    ParkingSpace space = parkingSpaceRepository
        .findByIdAndActiveTrue(request.getParkingSpaceId())
        .orElseThrow(() -> new ResourceNotFoundException(
            "Vaga " + request.getParkingSpaceId() + " não encontrada."));

    if (!Boolean.TRUE.equals(space.getType().getActive())) {
      throw new ResourceNotFoundException(
          "Tipo da vaga " + space.getCode() + " não encontrado ou inativo.");
    }
    if (Boolean.TRUE.equals(space.getBlocked())) {
      throw new BusinessRuleException(
          "A vaga " + space.getCode() + " está bloqueada.");
    }
    if (ticketRepository
        .existsByParkingSpaceIdAndExitTimeIsNullAndActiveTrueAndIdNot(space.getId(), id)) {
      throw new BusinessRuleException(
          "A vaga " + space.getCode() + " já está ocupada por outro ticket aberto.");
    }

    ticket.setParkingSpace(space);
    return TicketResponseDTO.fromEntity(ticketRepository.save(ticket));
  }
}
