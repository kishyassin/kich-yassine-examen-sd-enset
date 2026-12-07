package me.kichyassine.beneficiaryservice.query.controller;

import lombok.RequiredArgsConstructor;
import me.kichyassine.beneficiaryservice.query.entity.Beneficiary;
import me.kichyassine.beneficiaryservice.query.repository.BeneficiaryRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/beneficiary-service/query")
@RequiredArgsConstructor
public class BeneficiaryQueryController {

    private final BeneficiaryRepository beneficiaryRepository;

    @GetMapping("/all")
    public List<Beneficiary> findAll() {
        return beneficiaryRepository.findAll();
    }

    @GetMapping("/{id}")
    public Beneficiary findById(@PathVariable String id) {
        return beneficiaryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Beneficiary not found: " + id));
    }
}
