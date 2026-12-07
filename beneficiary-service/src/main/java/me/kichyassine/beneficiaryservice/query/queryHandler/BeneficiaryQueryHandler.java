package me.kichyassine.beneficiaryservice.query.queryHandler;

import lombok.RequiredArgsConstructor;
import me.kichyassine.beneficiaryservice.query.dtos.AllBeneficiariesDTO;
import me.kichyassine.beneficiaryservice.query.entity.Beneficiary;
import me.kichyassine.beneficiaryservice.query.exception.BeneficiaryNotFoundException;
import me.kichyassine.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import me.kichyassine.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import me.kichyassine.beneficiaryservice.query.repository.BeneficiaryRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class BeneficiaryQueryHandler {

    private final BeneficiaryRepository beneficiaryRepository;

    @QueryHandler
    public AllBeneficiariesDTO handleGetAllBeneficiariesQuery(GetAllBeneficiariesQuery query) {
        List<Beneficiary> all = beneficiaryRepository.findAll();
        return new AllBeneficiariesDTO(all);
    }

    @QueryHandler
    public Beneficiary handleGetBeneficiaryByIdQuery(GetBeneficiaryByIdQuery query) {
        return beneficiaryRepository.findById(query.id())
                .orElseThrow(() -> new BeneficiaryNotFoundException("Beneficiary with id " + query.id() + " not found"));
    }
}
