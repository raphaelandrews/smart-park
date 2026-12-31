package sh.andrews.smartpark.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.dto.request.RenewAccessTokenRequestDTO;
import sh.andrews.smartpark.dto.response.AccessTokenResponseDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.exception.BusinessRuleException;
import sh.andrews.smartpark.exception.InvalidRequestException;
import sh.andrews.smartpark.exception.ResourceGoneException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.AccessTokenModel;
import sh.andrews.smartpark.model.TicketModel;
import sh.andrews.smartpark.repository.AccessTokenRepository;
import sh.andrews.smartpark.repository.TicketRepository;

@Service
public class UC26Service {

    private final TicketRepository ticketRepository;
    private final AccessTokenRepository accessTokenRepository;
    private final Clock clock;

    public UC26Service(TicketRepository ticketRepository,
            AccessTokenRepository accessTokenRepository,
            Clock clock) {
        this.ticketRepository = ticketRepository;
        this.accessTokenRepository = accessTokenRepository;
        this.clock = clock;
    }

    @Transactional
    public AccessTokenResponseDTO renovarToken(Integer id, RenewAccessTokenRequestDTO request) {
        Integer duration = request.getValidadeMinutos();
        if (duration == null || duration < 1 || duration > 60) {
            throw new InvalidRequestException(
                    "A validade deve ser de 1 a 60 minutos.");
        }

        TicketModel ticket = ticketRepository.findActiveForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket " + id + " não encontrado."));

        if (ticket.getExitTime() != null) {
            throw new BusinessRuleException(
                    "Ticket encerrado não pode renovar token de acesso.");
        }

        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime validUntil = now.plusMinutes(duration);
        UUID token = UUID.randomUUID();

        AccessTokenModel accessToken = accessTokenRepository.findById(id)
                .orElseGet(() -> new AccessTokenModel(id, token, validUntil));
        accessToken.setAccessToken(token);
        accessToken.setValidUntil(validUntil);
        accessTokenRepository.save(accessToken);

        return new AccessTokenResponseDTO(id, token, validUntil);
    }

    @Transactional(readOnly = true)
    public TicketResponseDTO consultarAcesso(UUID token) {
        AccessTokenModel accessToken = accessTokenRepository.findByAccessToken(token)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Token de acesso não encontrado."));

        LocalDateTime now = LocalDateTime.now(clock);
        if (!now.isBefore(accessToken.getValidUntil())) {
            throw new ResourceGoneException("Token de acesso expirado.");
        }

        TicketModel ticket = ticketRepository.findById(accessToken.getTicketId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket " + accessToken.getTicketId() + " não encontrado."));

        if (!Boolean.TRUE.equals(ticket.getActive()) || ticket.getExitTime() != null) {
            throw new ResourceGoneException(
                    "Acesso não permitido para ticket encerrado ou inativo.");
        }

        return TicketResponseDTO.fromEntity(ticket);
    }
}
