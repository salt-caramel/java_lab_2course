package ru.tkachenko.businesslogic.domain.systemadministrators.entities;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ru.tkachenko.dataaccess.entities.BaseEntity;

import java.util.UUID;


@Getter
@NoArgsConstructor
public class SystemAdministrator extends BaseEntity {
    private UUID id;
    private String name;

}
