package me.kichyassine.beneficiaryservice.command.commands;

import me.kichyassine.beneficiaryservice.enumeration.PersonType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreateBeneficiaryCommand(
        @TargetAggregateIdentifier String id,
        String nom,
        String prenom,
        String rib,
        PersonType type
) {
}
