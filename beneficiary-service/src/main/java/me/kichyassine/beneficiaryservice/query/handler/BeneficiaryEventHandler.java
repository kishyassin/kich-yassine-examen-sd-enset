package me.kichyassine.beneficiaryservice.query.handler;

import lombok.RequiredArgsConstructor;
import me.kichyassine.beneficiaryservice.events.BeneficiaryCreatedEvent;
import me.kichyassine.beneficiaryservice.events.BeneficiaryDeletedEvent;
import me.kichyassine.beneficiaryservice.events.BeneficiaryUpdatedEvent;
import me.kichyassine.beneficiaryservice.query.entity.Beneficiary;
import me.kichyassine.beneficiaryservice.query.repository.BeneficiaryRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BeneficiaryEventHandler {

    private final BeneficiaryRepository beneficiaryRepository;

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        beneficiaryRepository.save(new Beneficiary(
                event.id(),
                event.nom(),
                event.prenom(),
                event.rib(),
                event.type()
        ));
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent event) {
        beneficiaryRepository.save(new Beneficiary(
                event.id(),
                event.nom(),
                event.prenom(),
                event.rib(),
                event.type()
        ));
    }

    @EventHandler
    public void on(BeneficiaryDeletedEvent event) {
        beneficiaryRepository.deleteById(event.id());
    }
}
