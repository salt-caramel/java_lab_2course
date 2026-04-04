package ru.tkachenko.dataaccess.entities.configuration;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.businesslogic.domain.details.entities.DetailEntity;
import ru.tkachenko.dataaccess.entities.BaseEntity;

import java.util.HashMap;

@Getter
@NoArgsConstructor
@SuperBuilder
@Entity(name="configurations")
@Table(name="configurations")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE configurations SET removed = true WHERE id = ?")
@NamedEntityGraph(name = "configuration_graph", attributeNodes = @NamedAttributeNode("details"))
public class ConfigurationEntity extends BaseEntity {

    @Setter
    @ManyToMany
    @JoinTable(name="configuration_detail_relation",
            joinColumns={@JoinColumn(name="configuration_id", referencedColumnName = "id")},
            inverseJoinColumns = {@JoinColumn(name="detail_id", referencedColumnName = "id")})
    @MapKeyColumn(name = "details_key")
    private HashMap<String, DetailEntity> details;
}
