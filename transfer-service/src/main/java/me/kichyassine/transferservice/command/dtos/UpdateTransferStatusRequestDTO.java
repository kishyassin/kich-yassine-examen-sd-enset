package me.kichyassine.transferservice.command.dtos;

import me.kichyassine.transferservice.enumeration.TransferStatus;

public record UpdateTransferStatusRequestDTO(TransferStatus status) {
}
