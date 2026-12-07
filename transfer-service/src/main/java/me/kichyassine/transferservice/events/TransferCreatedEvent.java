package me.kichyassine.transferservice.events;

import me.kichyassine.transferservice.enumeration.TransferStatus;
import me.kichyassine.transferservice.enumeration.TransferType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferCreatedEvent(
        String id,
        String beneficiaryId,
        String sourceRib,
        BigDecimal montant,
        String description,
        LocalDateTime date,
        TransferType type,
        TransferStatus status
) {
}
