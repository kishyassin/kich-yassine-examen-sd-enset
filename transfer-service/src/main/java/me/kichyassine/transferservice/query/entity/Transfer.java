package me.kichyassine.transferservice.query.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.*;
import me.kichyassine.transferservice.enumeration.TransferStatus;
import me.kichyassine.transferservice.enumeration.TransferType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class Transfer {
    @Id
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal montant;
    private String description;
    private LocalDateTime date;
    @Enumerated(EnumType.STRING)
    private TransferType type;
    @Enumerated(EnumType.STRING)
    private TransferStatus status;
}
