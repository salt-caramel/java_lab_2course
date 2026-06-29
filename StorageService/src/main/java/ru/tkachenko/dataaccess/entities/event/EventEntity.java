package ru.tkachenko.dataaccess.entities.event;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.businesslogic.messaging.events.EventSubtype;
import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.dataaccess.entities.BaseInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.BaseInWarehouseEntityGeneratedId;

import java.util.UUID;

@Entity(name="events")
@Table(name="events")
@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE events SET removed = true WHERE id = ?")
public class EventEntity extends BaseInWarehouseEntityGeneratedId {

    @Enumerated(EnumType.STRING)
    private EventType type;
    @Enumerated(EnumType.STRING)
    private EventSubtype subtype;
    private String payload;
    @Setter
    @Enumerated(EnumType.STRING)
    private EventStatus status;
}
