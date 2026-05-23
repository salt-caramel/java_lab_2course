package ru.tkachenko.businesslogic.messaging.events.orders;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ru.tkachenko.businesslogic.messaging.events.Event;

import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderSentForApprovalInStorageOrderWithSpecificConfigurationEvent extends Event {
    private UUID sourceOrderId;
    private UUID carInStockId;
    private UUID configurationId;
    private OrderWithSpecificConfigurationEventType type;
}
