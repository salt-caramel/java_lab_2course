package ru.tkachenko.dataaccess.entities.client;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.dataaccess.entities.BaseEntity;

@Getter
@SuperBuilder
@NoArgsConstructor
@Entity(name="clients")
@Table(name="clients")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE clients SET removed = true WHERE id = ?")
public class ClientEntity extends BaseEntity {
    private String name;
}
