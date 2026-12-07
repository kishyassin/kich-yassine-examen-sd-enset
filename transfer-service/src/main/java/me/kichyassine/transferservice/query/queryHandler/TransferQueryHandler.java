package me.kichyassine.transferservice.query.queryHandler;

import lombok.RequiredArgsConstructor;
import me.kichyassine.transferservice.query.dtos.AllTransfersDTO;
import me.kichyassine.transferservice.query.entity.Transfer;
import me.kichyassine.transferservice.query.exception.TransferNotFoundException;
import me.kichyassine.transferservice.query.queries.GetAllTransfersQuery;
import me.kichyassine.transferservice.query.queries.GetTransferByIdQuery;
import me.kichyassine.transferservice.query.queries.GetTransfersByBeneficiaryIdQuery;
import me.kichyassine.transferservice.query.repository.TransferRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TransferQueryHandler {

    private final TransferRepository transferRepository;

    @QueryHandler
    public AllTransfersDTO handleGetAllTransfersQuery(GetAllTransfersQuery query) {
        return new AllTransfersDTO(transferRepository.findAll());
    }

    @QueryHandler
    public Transfer handleGetTransferByIdQuery(GetTransferByIdQuery query) {
        return transferRepository.findById(query.id())
                .orElseThrow(() -> new TransferNotFoundException("Transfer with id " + query.id() + " not found"));
    }

    @QueryHandler
    public AllTransfersDTO handleGetTransfersByBeneficiaryIdQuery(GetTransfersByBeneficiaryIdQuery query) {
        return new AllTransfersDTO(transferRepository.findByBeneficiaryId(query.beneficiaryId()));
    }

    @McpTool(description = "Get all bank transfers")
    public List<Transfer> getAllTransfers() {
        return transferRepository.findAll();
    }

    @McpTool(description = "Get a bank transfer by id")
    public Transfer getTransferById(@McpToolParam(description = "The id of the transfer") String id) {
        return transferRepository.findById(id)
                .orElseThrow(() -> new TransferNotFoundException("Transfer with id " + id + " not found"));
    }

    @McpTool(description = "Get all bank transfers for a beneficiary")
    public List<Transfer> getTransfersByBeneficiaryId(
            @McpToolParam(description = "The beneficiary id") String beneficiaryId) {
        return transferRepository.findByBeneficiaryId(beneficiaryId);
    }
}
