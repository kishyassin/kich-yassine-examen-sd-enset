package me.kichyassine.transferservice.command.controller;

import lombok.RequiredArgsConstructor;
import me.kichyassine.transferservice.command.commands.CreateTransferCommand;
import me.kichyassine.transferservice.command.commands.UpdateTransferStatusCommand;
import me.kichyassine.transferservice.command.dtos.CreateTransferRequestDTO;
import me.kichyassine.transferservice.command.dtos.UpdateTransferStatusRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api/transfer-service/command")
@RequiredArgsConstructor
public class TransferCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping("/create")
    public CompletableFuture<String> createTransfer(@RequestBody CreateTransferRequestDTO requestDTO) {
        return commandGateway.send(new CreateTransferCommand(
                UUID.randomUUID().toString(),
                requestDTO.beneficiaryId(),
                requestDTO.sourceRib(),
                requestDTO.montant(),
                requestDTO.description(),
                requestDTO.type()
        ));
    }

    @PutMapping("/update-status/{id}")
    public CompletableFuture<String> updateStatus(
            @PathVariable String id,
            @RequestBody UpdateTransferStatusRequestDTO requestDTO) {
        return commandGateway.send(new UpdateTransferStatusCommand(id, requestDTO.status()));
    }

    @GetMapping("/events/{transferId}")
    public Stream<?> eventsStream(@PathVariable String transferId) {
        return eventStore.readEvents(transferId).asStream();
    }

    @ExceptionHandler(Exception.class)
    public String handleAllExceptions(Exception e) {
        return "Error: " + e.getMessage();
    }
}
