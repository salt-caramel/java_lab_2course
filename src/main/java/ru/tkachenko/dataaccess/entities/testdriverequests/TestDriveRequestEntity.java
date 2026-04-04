package ru.tkachenko.dataaccess.entities.testdriverequests;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.dataaccess.entities.BaseEntity;
import ru.tkachenko.dataaccess.entities.client.ClientEntity;
import ru.tkachenko.dataaccess.entities.testdrivecar.TestDriveCarEntity;

import java.time.Instant;

@Getter
@NoArgsConstructor
@Entity(name="test_drive_requests")
@Table(name="test_drive_requests")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE test_drive_requests SET removed = true WHERE id = ?")
public class TestDriveRequestEntity extends BaseEntity {

    @Setter
    @ManyToOne
    @JoinColumn(name="client_id")
    private ClientEntity client;
    @Setter
    @OneToOne
    @JoinColumn(name="test_drive_car_id")
    private TestDriveCarEntity testDriveCar;
    @Column(name="date_and_time")
    private Instant dateAndTime;

}
