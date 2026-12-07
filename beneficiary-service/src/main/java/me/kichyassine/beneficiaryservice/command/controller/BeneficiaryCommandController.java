package me.kichyassine.beneficiaryservice.command.controller;

import lombok.RequiredArgsConstructor;
import me.kichyassine.beneficiaryservice.command.commands.CreateBeneficiaryCommand;
import me.kichyassine.beneficiaryservice.command.commands.DeleteBeneficiaryCommand;
import me.kichyassine.beneficiaryservice.command.commands.UpdateBeneficiaryCommand;
import me.kichyassine.beneficiaryservice.command.dtos.BeneficiaryRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api/beneficiary-service/command")
@RequiredArgsConstructor
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping("/create")
    public CompletableFuture<String> createBeneficiary(@RequestBody BeneficiaryRequestDTO requestDTO) {
        return commandGateway.send(new CreateBeneficiaryCommand(
                UUID.randomUUID().toString(),
                requestDTO.nom(),
                requestDTO.prenom(),
                requestDTO.rib(),
                requestDTO.type()
        ));
    }

    @PutMapping("/update/{id}")
    public CompletableFuture<String> updateBeneficiary(@PathVariable String id, @RequestBody BeneficiaryRequestDTO requestDTO) {
        return commandGateway.send(new UpdateBeneficiaryCommand(
                id,
                requestDTO.nom(),
                requestDTO.prenom(),
                requestDTO.rib(),
                requestDTO.type()
        ));
    }

    @DeleteMapping("/delete/{id}")
    public CompletableFuture<String> deleteBeneficiary(@PathVariable String id) {
        return commandGateway.send(new DeleteBeneficiaryCommand(id));
    }

    @GetMapping("/events/{beneficiaryId}")
    public Stream<?> eventsStream(@PathVariable String beneficiaryId) {
        return eventStore.readEvents(beneficiaryId).asStream();
    }

    @ExceptionHandler(Exception.class)
    public String handleAllExceptions(Exception e) {
        return "Error: " + e.getMessage();
    }
}
