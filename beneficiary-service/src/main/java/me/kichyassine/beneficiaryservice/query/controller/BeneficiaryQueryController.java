package me.kichyassine.beneficiaryservice.query.controller;

import lombok.RequiredArgsConstructor;
import me.kichyassine.beneficiaryservice.query.dtos.AllBeneficiariesDTO;
import me.kichyassine.beneficiaryservice.query.entity.Beneficiary;
import me.kichyassine.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import me.kichyassine.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/beneficiary-service/query")
@RequiredArgsConstructor
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<AllBeneficiariesDTO> getAll() {
        return queryGateway.query(new GetAllBeneficiariesQuery(), AllBeneficiariesDTO.class);
    }

    @GetMapping("/{id}")
    public CompletableFuture<Beneficiary> getById(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id), Beneficiary.class);
    }

    @ExceptionHandler(Exception.class)
    public String handleAllExceptions(Exception e) {
        return "Error: " + e.getMessage();
    }
}
