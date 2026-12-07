package me.kichyassine.transferservice.command.dtos;

import me.kichyassine.transferservice.enumeration.TransferType;

import java.math.BigDecimal;

public record CreateTransferRequestDTO(
        String beneficiaryId,
        String sourceRib,
        BigDecimal montant,
        String description,
        TransferType type
) {
}
