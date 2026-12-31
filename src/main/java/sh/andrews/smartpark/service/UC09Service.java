package sh.andrews.smartpark.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.ParkingSpaceBlockRequestDTO;
import sh.andrews.smartpark.dto.response.ParkingSpaceResponseDTO;
import sh.andrews.smartpark.exception.BusinessRuleException;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.ParkingSpaceModel;
import sh.andrews.smartpark.repository.ParkingSpaceRepository;
import sh.andrews.smartpark.repository.TicketRepository;

@Service
public class UC09Service {

    private final ParkingSpaceRepository parkingSpaceRepository;
    private final TicketRepository ticketRepository;

    public UC09Service(ParkingSpaceRepository parkingSpaceRepository,
            TicketRepository ticketRepository) {
        this.parkingSpaceRepository = parkingSpaceRepository;
        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public ParkingSpaceResponseDTO atualizarBloqueio(Integer id,
            ParkingSpaceBlockRequestDTO request) {
        Boolean bloqueada = request.getBloqueada();

        if (bloqueada == null) {
            throw new InvalidRequestException(
                    "Informe o campo 'bloqueada' com true para bloquear ou false para liberar.");
        }

        ParkingSpaceModel space = parkingSpaceRepository.findByParkingSpaceIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vaga " + id + " não encontrada ou inativa."));

        if (bloqueada) {
            String motivo = request.getMotivoBloqueio() == null
                    ? ""
                    : request.getMotivoBloqueio().trim();

            if (motivo.length() < 3 || motivo.length() > 255) {
                throw new InvalidRequestException(
                        "O motivo do bloqueio deve ter entre 3 e 255 caracteres.");
            }

            if (ticketRepository
                    .existsByParkingSpace_ParkingSpaceIdAndExitTimeIsNullAndActiveTrue(id)) {
                throw new BusinessRuleException(
                        "A vaga " + space.getCode()
                                + " está ocupada por um ticket aberto e não pode ser bloqueada.");
            }

            space.setBlocked(true);
            space.setBlockingReason(motivo);
        } else {
            space.setBlocked(false);
            space.setBlockingReason(null);
        }

        return ParkingSpaceResponseDTO.fromEntity(parkingSpaceRepository.save(space));
    }
}
