package ru.tkachenko.dataaccess.entities.warehouseadministrator;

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
@Entity(name="warehouse_administrator")
@Table(name="warehouse_administrator")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE warehouse_administrator SET removed = true WHERE id = ?")
public class WarehouseAdministratorEntity extends BaseEntity {
    private String name;
}
