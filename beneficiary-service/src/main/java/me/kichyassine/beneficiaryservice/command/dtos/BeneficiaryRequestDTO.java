package me.kichyassine.beneficiaryservice.command.dtos;

import me.kichyassine.beneficiaryservice.enumeration.PersonType;

public record BeneficiaryRequestDTO(String nom, String prenom, String rib, PersonType type) {
}
