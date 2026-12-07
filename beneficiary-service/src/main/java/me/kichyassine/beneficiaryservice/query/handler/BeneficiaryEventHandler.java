package me.kichyassine.beneficiaryservice.query.handler;

import lombok.RequiredArgsConstructor;
import me.kichyassine.beneficiaryservice.events.BeneficiaryCreatedEvent;
import me.kichyassine.beneficiaryservice.events.BeneficiaryDeletedEvent;
import me.kichyassine.beneficiaryservice.events.BeneficiaryUpdatedEvent;
import me.kichyassine.beneficiaryservice.query.entity.Beneficiary;
import me.kichyassine.beneficiaryservice.query.repository.BeneficiaryRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BeneficiaryEventHandler {

    private final BeneficiaryRepository beneficiaryRepository;

    @EventHandler
    public void handleCreateBeneficiaryEvent(BeneficiaryCreatedEvent event) {
        Beneficiary beneficiary = Beneficiary.builder()
                .id(event.id())
                .nom(event.nom())
                .prenom(event.prenom())
                .rib(event.rib())
                .type(event.type())
                .build();
        beneficiaryRepository.save(beneficiary);
    }

    @EventHandler
    public void handleUpdateBeneficiaryEvent(BeneficiaryUpdatedEvent event) {
        Beneficiary beneficiary = Beneficiary.builder()
                .id(event.id())
                .nom(event.nom())
                .prenom(event.prenom())
                .rib(event.rib())
                .type(event.type())
                .build();
        beneficiaryRepository.save(beneficiary);
    }

    @EventHandler
    public void handleDeleteBeneficiaryEvent(BeneficiaryDeletedEvent event) {
        beneficiaryRepository.deleteById(event.id());
    }
}
