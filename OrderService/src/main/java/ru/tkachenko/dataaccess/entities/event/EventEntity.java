package ru.tkachenko.dataaccess.entities.event;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.businesslogic.messaging.events.EventSubtype;
import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.dataaccess.entities.BaseInOrderEntity;
import ru.tkachenko.dataaccess.entities.BaseInOrderEntityGeneratedId;

@Entity(name="events")
@Table(name="events")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE events SET removed = true WHERE id = ?")
public class EventEntity extends BaseInOrderEntityGeneratedId {

    @Enumerated(EnumType.STRING)
    private EventType type;
    @Enumerated(EnumType.STRING)
    private EventSubtype subtype;
    private String payload;
    @Setter
    @Enumerated(EnumType.STRING)
    private EventStatus status;
}
