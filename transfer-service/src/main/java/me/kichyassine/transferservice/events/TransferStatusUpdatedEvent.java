package me.kichyassine.transferservice.events;

import me.kichyassine.transferservice.enumeration.TransferStatus;

public record TransferStatusUpdatedEvent(String id, TransferStatus status) {
}
