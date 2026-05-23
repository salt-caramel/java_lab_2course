package ru.tkachenko.dataaccess.entities.testdriverequests;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.dataaccess.entities.BaseInOrderEntity;
import ru.tkachenko.dataaccess.entities.BaseInOrderEntityGeneratedId;
import ru.tkachenko.dataaccess.entities.testdrivecar.TestDriveCarEntity;

import java.time.Instant;
import java.util.UUID;

@Getter
@NoArgsConstructor
@Entity(name="test_drive_requests")
@Table(name="test_drive_requests")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE test_drive_requests SET removed = true WHERE id = ?")
public class TestDriveRequestEntity extends BaseInOrderEntityGeneratedId {

    @Setter
    private UUID clientId;
    @Setter
    @OneToOne
    @JoinColumn(name="test_drive_car_id")
    private TestDriveCarEntity testDriveCar;
    @Column(name="date_and_time")
    private Instant dateAndTime;

}
