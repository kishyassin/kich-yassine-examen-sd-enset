package me.kichyassine.beneficiaryservice.events;

import me.kichyassine.beneficiaryservice.enumeration.PersonType;

public record BeneficiaryUpdatedEvent(String id, String nom, String prenom, String rib, PersonType type) {
}
