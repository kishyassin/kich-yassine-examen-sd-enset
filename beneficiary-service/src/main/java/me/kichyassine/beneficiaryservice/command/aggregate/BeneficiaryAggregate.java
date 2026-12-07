package me.kichyassine.beneficiaryservice.command.aggregate;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import me.kichyassine.beneficiaryservice.command.commands.CreateBeneficiaryCommand;
import me.kichyassine.beneficiaryservice.command.commands.DeleteBeneficiaryCommand;
import me.kichyassine.beneficiaryservice.command.commands.UpdateBeneficiaryCommand;
import me.kichyassine.beneficiaryservice.command.exception.InvalidRibException;
import me.kichyassine.beneficiaryservice.enumeration.PersonType;
import me.kichyassine.beneficiaryservice.events.BeneficiaryCreatedEvent;
import me.kichyassine.beneficiaryservice.events.BeneficiaryDeletedEvent;
import me.kichyassine.beneficiaryservice.events.BeneficiaryUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@AllArgsConstructor
@NoArgsConstructor
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType type;




    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        if (!isValidRib(command.rib())) {
            throw new InvalidRibException("Invalid RIB (expected 24 digits): " + command.rib());
        }

        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                command.id(),
                command.nom(),
                command.prenom(),
                command.rib(),
                command.type()
        ));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        if (!isValidRib(command.rib())) {
            throw new InvalidRibException("Invalid RIB (expected 24 digits): " + command.rib());
        }

        AggregateLifecycle.apply(new BeneficiaryUpdatedEvent(
                command.id(),
                command.nom(),
                command.prenom(),
                command.rib(),
                command.type()
        ));
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand command) {
        AggregateLifecycle.apply(new BeneficiaryDeletedEvent(command.id()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.id();
        this.nom = event.nom();
        this.prenom = event.prenom();
        this.rib = event.rib();
        this.type = event.type();
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent event) {
        this.nom = event.nom();
        this.prenom = event.prenom();
        this.rib = event.rib();
        this.type = event.type();
    }

    @EventSourcingHandler
    public void on(BeneficiaryDeletedEvent event) {

        AggregateLifecycle.markDeleted();
    }



    private boolean isValidRib(String rib) {
        return rib != null && rib.matches("\\d{24}") && !rib.matches("0{24}");
    }
}
