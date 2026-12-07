package me.kichyassine.transferservice.command.aggregate;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import me.kichyassine.transferservice.command.commands.CreateTransferCommand;
import me.kichyassine.transferservice.command.commands.UpdateTransferStatusCommand;
import me.kichyassine.transferservice.command.exception.InsufficientBalanceException;
import me.kichyassine.transferservice.command.exception.InvalidStatusTransitionException;
import me.kichyassine.transferservice.command.exception.InvalidTransferAmountException;
import me.kichyassine.transferservice.enumeration.TransferStatus;
import me.kichyassine.transferservice.enumeration.TransferType;
import me.kichyassine.transferservice.events.TransferCreatedEvent;
import me.kichyassine.transferservice.events.TransferStatusUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Aggregate
@AllArgsConstructor
@NoArgsConstructor
public class TransferAggregate {

    private static final BigDecimal MIN_AMOUNT = BigDecimal.valueOf(100);
    private static final BigDecimal SIMULATED_ACCOUNT_BALANCE = BigDecimal.valueOf(10000);

    @AggregateIdentifier
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal montant;
    private String description;
    private LocalDateTime date;
    private TransferType type;
    private TransferStatus status;

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        if (command.montant() == null || command.montant().compareTo(MIN_AMOUNT) <= 0) {
            throw new InvalidTransferAmountException("Transfer amount must be strictly greater than 100 DH");
        }
        if (!hasSufficientBalance(command.sourceRib(), command.montant())) {
            throw new InsufficientBalanceException("Insufficient balance on source account: " + command.sourceRib());
        }

        AggregateLifecycle.apply(new TransferCreatedEvent(
                command.id(),
                command.beneficiaryId(),
                command.sourceRib(),
                command.montant(),
                command.description(),
                LocalDateTime.now(),
                command.type(),
                TransferStatus.PENDING
        ));
    }

    @CommandHandler
    public void handle(UpdateTransferStatusCommand command) {
        if (!canTransitionTo(this.status, command.status())) {
            throw new InvalidStatusTransitionException(
                    "Invalid status transition from " + this.status + " to " + command.status());
        }
        AggregateLifecycle.apply(new TransferStatusUpdatedEvent(command.id(), command.status()));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.id();
        this.beneficiaryId = event.beneficiaryId();
        this.sourceRib = event.sourceRib();
        this.montant = event.montant();
        this.description = event.description();
        this.date = event.date();
        this.type = event.type();
        this.status = event.status();
    }

    @EventSourcingHandler
    public void on(TransferStatusUpdatedEvent event) {
        this.status = event.status();
    }

    /**
     * Simulates checking the source account balance for the POC.
     */
    private boolean hasSufficientBalance(String sourceRib, BigDecimal montant) {
        return sourceRib != null && !sourceRib.isBlank() && montant.compareTo(SIMULATED_ACCOUNT_BALANCE) <= 0;
    }

    private boolean canTransitionTo(TransferStatus currentStatus, TransferStatus nextStatus) {
        if (nextStatus == null || currentStatus != TransferStatus.PENDING) {
            return false;
        }
        return nextStatus == TransferStatus.EXECUTED
                || nextStatus == TransferStatus.REJECTED
                || nextStatus == TransferStatus.CANCELED;
    }
}
