package com.example.readtrackingservice.storage;

import com.example.readtrackingservice.entities.MessageDeliveries;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;

public interface MessageDeliveryStorage extends JpaRepository<MessageDeliveries, Long> {

    long countByMessage_Id(long messageId);
    boolean existsByMessage_IdAndCustomer_Id(long messageId, long customerId);
    boolean existsByMessage_IdAndCustomer_IdAndHiddenFalse(long messageId, long customerId);

    @Query("""
        select distinct messageDelivery.message.id
        from MessageDeliveries messageDelivery
        where messageDelivery.deliveredAt >= :since
        order by messageDelivery.message.id desc
        """)
    List<Long> findDeliveredMessageIdsSince(Instant since);

    @Modifying
    @Query(value = """
        INSERT IGNORE INTO message_deliveries (message_id, customer_id)
        SELECT :messageId, customer.id
        FROM customers customer
        """, nativeQuery = true)
    int deliverToAllCustomers(@Param("messageId") long messageId);

    @Modifying
    @Query("""
       update MessageDeliveries messageDelivery
       set messageDelivery.hidden = true
       where messageDelivery.message.id = :messageId
       and messageDelivery.customer.id = :customerId
       """)
    int hideForCustomer(long messageId, long customerId);
}
