package ru.tkachenko.dataaccess.entities.systemadministrator;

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
@Entity(name="system_administrator")
@Table(name="system_administrator")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE system_administrator SET removed = true WHERE id = ?")
public class SystemAdministratorEntity extends BaseEntity {
    private String name;
}
