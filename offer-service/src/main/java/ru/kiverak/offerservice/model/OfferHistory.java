package ru.kiverak.offerservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;
import ru.kiverak.offerservice.enums.OfferHistoryStatus;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "offer_history")
public class OfferHistory {

    @Id
    @Builder.Default
    private UUID id = UUID.randomUUID();

    @Field("offer_id")
    @Indexed(name = "offer_history_offer_id_idx")
    private UUID offerId;

    @Field(name = "status", targetType = FieldType.STRING)
    private OfferHistoryStatus status;

    @Field("action_date")
    private Instant actionDate;

}
