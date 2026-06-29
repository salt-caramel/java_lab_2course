package ru.tkachenko.dataaccess.entities.details;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

@NoArgsConstructor
@Entity(name="rudder")
@DiscriminatorValue("RudderInWarehouseEntity")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE details SET removed = true WHERE id = ?")
public class RudderInWarehouseEntity extends DetailInWarehouseEntity {}
