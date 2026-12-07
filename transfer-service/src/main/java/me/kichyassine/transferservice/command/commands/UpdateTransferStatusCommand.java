package me.kichyassine.transferservice.command.commands;

import me.kichyassine.transferservice.enumeration.TransferStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateTransferStatusCommand(
        @TargetAggregateIdentifier String id,
        TransferStatus status
) {
}
