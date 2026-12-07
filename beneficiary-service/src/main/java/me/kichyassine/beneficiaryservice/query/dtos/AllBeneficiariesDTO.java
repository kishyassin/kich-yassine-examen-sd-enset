package me.kichyassine.beneficiaryservice.query.dtos;

import me.kichyassine.beneficiaryservice.query.entity.Beneficiary;

import java.util.List;

public record AllBeneficiariesDTO(List<Beneficiary> beneficiaries) {
}
