package me.kichyassine.transferservice.query.dtos;

import me.kichyassine.transferservice.query.entity.Transfer;

import java.util.List;

public record AllTransfersDTO(List<Transfer> transfers) {
}
