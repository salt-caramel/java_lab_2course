package ru.tkachenko.dataaccess.entities.configuration;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.dataaccess.entities.BaseInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.BaseInWarehouseEntityNoGeneratedId;
import ru.tkachenko.dataaccess.entities.details.DetailInWarehouseEntity;

import java.util.Map;

@Getter
@NoArgsConstructor
@Entity(name="configurations")
@Table(name="configurations")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE configurations SET removed = true WHERE id = ?")
@NamedEntityGraph(name = "configuration_graph", attributeNodes = @NamedAttributeNode("details"))
public class ConfigurationInWarehouseEntity extends BaseInWarehouseEntityNoGeneratedId {

    @Setter
    @ManyToMany
    @Cascade(org.hibernate.annotations.CascadeType.MERGE)
    @JoinTable(name="configuration_detail_relation",
            joinColumns={@JoinColumn(name="configuration_id", referencedColumnName = "id")},
            inverseJoinColumns = {@JoinColumn(name="detail_id", referencedColumnName = "id")})
    @MapKeyColumn(name = "details_key")
    private Map<String, DetailInWarehouseEntity> details;
}
