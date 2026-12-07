package me.kichyassine.transferservice.query.controller;

import lombok.RequiredArgsConstructor;
import me.kichyassine.transferservice.query.dtos.AllTransfersDTO;
import me.kichyassine.transferservice.query.entity.Transfer;
import me.kichyassine.transferservice.query.queries.GetAllTransfersQuery;
import me.kichyassine.transferservice.query.queries.GetTransferByIdQuery;
import me.kichyassine.transferservice.query.queries.GetTransfersByBeneficiaryIdQuery;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/transfer-service/query")
@RequiredArgsConstructor
public class TransferQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<AllTransfersDTO> getAll() {
        return queryGateway.query(new GetAllTransfersQuery(), AllTransfersDTO.class);
    }

    @GetMapping("/{id}")
    public CompletableFuture<Transfer> getById(@PathVariable String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), Transfer.class);
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public CompletableFuture<AllTransfersDTO> getByBeneficiaryId(@PathVariable String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryIdQuery(beneficiaryId), AllTransfersDTO.class);
    }

    @ExceptionHandler(Exception.class)
    public String handleAllExceptions(Exception e) {
        return "Error: " + e.getMessage();
    }
}
