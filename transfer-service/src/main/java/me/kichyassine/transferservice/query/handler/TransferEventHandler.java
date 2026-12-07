package me.kichyassine.transferservice.query.handler;

import lombok.RequiredArgsConstructor;
import me.kichyassine.transferservice.events.TransferCreatedEvent;
import me.kichyassine.transferservice.events.TransferStatusUpdatedEvent;
import me.kichyassine.transferservice.query.entity.Transfer;
import me.kichyassine.transferservice.query.exception.TransferNotFoundException;
import me.kichyassine.transferservice.query.repository.TransferRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransferEventHandler {

    private final TransferRepository transferRepository;

    @EventHandler
    public void handleTransferCreatedEvent(TransferCreatedEvent event) {
        Transfer transfer = Transfer.builder()
                .id(event.id())
                .beneficiaryId(event.beneficiaryId())
                .sourceRib(event.sourceRib())
                .montant(event.montant())
                .description(event.description())
                .date(event.date())
                .type(event.type())
                .status(event.status())
                .build();
        transferRepository.save(transfer);
    }

    @EventHandler
    public void handleTransferStatusUpdatedEvent(TransferStatusUpdatedEvent event) {
        Transfer transfer = transferRepository.findById(event.id())
                .orElseThrow(() -> new TransferNotFoundException("Transfer with id " + event.id() + " not found"));
        transfer.setStatus(event.status());
        transferRepository.save(transfer);
    }
}
