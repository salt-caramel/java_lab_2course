package ru.tkachenko.dataaccess.entities.configuration;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.dataaccess.entities.BaseInOrderEntity;
import ru.tkachenko.dataaccess.entities.BaseInOrderEntityGeneratedId;
import ru.tkachenko.dataaccess.entities.BaseInOrderEntityNoGeneratedId;
import ru.tkachenko.dataaccess.entities.details.DetailInOrderEntity;

import java.util.Map;

@Getter
@NoArgsConstructor
@Entity(name="configurations")
@Table(name="configurations")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE configurations SET removed = true WHERE id = ?")
@NamedEntityGraph(name = "configuration_graph", attributeNodes = @NamedAttributeNode("details"))
public class ConfigurationInOrderEntity extends BaseInOrderEntityNoGeneratedId {

    @Column(name="is_default")
    private Boolean isDefault;

    @Setter
    @ManyToMany
    @JoinTable(name="configuration_detail_relation",
            joinColumns={@JoinColumn(name="configuration_id", referencedColumnName = "id")},
            inverseJoinColumns = {@JoinColumn(name="detail_id", referencedColumnName = "id")})
    @MapKeyColumn(name = "details_key")
    private Map<String, DetailInOrderEntity> details;
}
