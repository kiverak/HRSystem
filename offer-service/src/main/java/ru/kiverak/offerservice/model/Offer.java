package ru.kiverak.offerservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import ru.kiverak.offerservice.enums.ExperienceLevel;
import ru.kiverak.offerservice.enums.ProposalStatus;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "offers")
public class Offer {

    @Id
    @Builder.Default
    private UUID id = UUID.randomUUID();

    @Field("name")
    private String name;

    @Field("candidate_id")
    @Indexed(name = "offer_candidate_id_idx")
    private Long candidateId;

    @Field("status")
    private ProposalStatus status;

    @Field("level")
    private ExperienceLevel level;

    @Field("salary")
    private Integer salary;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
