package sh.andrews.smartpark.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sh.andrews.smartpark.exception.BusinessRuleException;
import sh.andrews.smartpark.exception.ResourceNotFoundException;
import sh.andrews.smartpark.model.TariffModel;
import sh.andrews.smartpark.repository.TariffRepository;
import sh.andrews.smartpark.repository.TicketRepository;

@Service
public class UC20Service {

    private final TariffRepository tariffRepository;
    private final TicketRepository ticketRepository;

    public UC20Service(TariffRepository tariffRepository,
            TicketRepository ticketRepository) {
        this.tariffRepository = tariffRepository;
        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public void deactivate(Integer id) {
        TariffModel tariff = tariffRepository.findByTariffIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tarifa " + id + " não encontrada ou inativa."));

        if (ticketRepository.existsByTariff_TariffIdAndExitTimeIsNullAndActiveTrue(id)) {
            throw new BusinessRuleException(
                    "A tarifa está vinculada a um ticket aberto e não pode ser inativada.");
        }

        tariff.setActive(false);
        tariffRepository.save(tariff);
    }
}
