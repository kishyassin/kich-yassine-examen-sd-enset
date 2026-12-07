package me.kichyassine.beneficiaryservice.query.repository;

import me.kichyassine.beneficiaryservice.query.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, String> {
}
