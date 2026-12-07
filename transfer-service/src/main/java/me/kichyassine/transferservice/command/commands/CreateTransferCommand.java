package me.kichyassine.transferservice.command.commands;

import me.kichyassine.transferservice.enumeration.TransferType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

public record CreateTransferCommand(
        @TargetAggregateIdentifier String id,
        String beneficiaryId,
        String sourceRib,
        BigDecimal montant,
        String description,
        TransferType type
) {
}
