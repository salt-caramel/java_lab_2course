package ru.tkachenko.dataaccess.entities.event;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.time.Instant;
import java.util.UUID;

@Entity(name="consume_events")
@Table(name="consume_events")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE consume_events SET removed = true WHERE id = ?")
public class ConsumeEventEntity {
    @Id
    private UUID id;
    @CreationTimestamp
    @Column(name="processed_at")
    @Setter
    private Instant processedAt;
    private Boolean removed = false;
    @Setter
    @Enumerated(EnumType.STRING)
    private ConsumeEventStatus status;
}
