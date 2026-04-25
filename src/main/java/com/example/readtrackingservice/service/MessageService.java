package com.example.readtrackingservice.service;

import com.example.readtrackingservice.controller.*;
import com.example.readtrackingservice.entities.Message;
import com.example.readtrackingservice.entities.MessageEngagement;
import com.example.readtrackingservice.entities.ReadMessage;
import com.example.readtrackingservice.storage.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class MessageService {

    private final MessageDeliveryStorage messageDeliveryStorage;
    private final CustomerStorage customerStorage;
    private final MessageStorage messageStorage;
    private final ReadMessageStorage readMessageStorage;
    private final SlackService slackService;
    private final MessageEngagementStorage messageEngagementStorage;

    public MessageService(CustomerStorage customerStorage,
                          MessageStorage messageStorage,
                          ReadMessageStorage readMessageStorage,
                          MessageDeliveryStorage messageDeliveryStorage,
                          MessageEngagementStorage messageEngagementStorage,
                          SlackService slackService) {
                              this.customerStorage = customerStorage;
                              this.messageStorage = messageStorage;
                              this.readMessageStorage = readMessageStorage;
                              this.messageDeliveryStorage = messageDeliveryStorage;
                              this.messageEngagementStorage = messageEngagementStorage;
                              this.slackService = slackService;
    }

    @Transactional
    public CreateMessageResponse createMessageAndDeliverToAll(CreateMessageRequest req) {

        var msg = new Message();
        msg.setTitle(req.title());
        msg.setBody(req.body());
        msg.setActive(true);
        msg.setCreatedAt(Instant.now());

        var saved = messageStorage.save(msg);
        int delivered = messageDeliveryStorage.deliverToAllCustomers(saved.getId());
        return new CreateMessageResponse(saved.getId(), delivered);
    }


    public PagedMessageResponse listMessagesForCustomer(long customerId, int page, int size) {

        if (page < 0 || size <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parametrii invalizi");
        }

        var messages = messageStorage.findByActiveTrueOrderByIdDesc();

        var visibleMessages = messages.stream()
            .filter(message ->
                messageDeliveryStorage.existsByMessage_IdAndCustomer_IdAndHiddenFalse(
                    message.getId(),
                    customerId
                )
            )
            .map(message -> new MessageStatus(
                message.getId(),
                message.getTitle(),
                message.getBody(),
                readMessageStorage.existsByMessage_IdAndCustomer_Id(
                    message.getId(),
                    customerId
                )
            ))
        .toList();

        long totalElements = visibleMessages.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int fromIndex = page * size;

        if (fromIndex >= visibleMessages.size()) {
            return new PagedMessageResponse(
                List.of(), page, size, totalElements, totalPages
            );
        }

        int toIndex = Math.min(fromIndex + size, visibleMessages.size());
        var pageContent = visibleMessages.subList(fromIndex, toIndex);

        return new PagedMessageResponse(
            pageContent, page, size, totalElements, totalPages
        );
    }

    @Transactional
    public void markRead(long customerId, long messageId) {

        if (!messageDeliveryStorage.existsByMessage_IdAndCustomer_Id(messageId, customerId)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Mesajul nu a fost livrat la customer: " + customerId
            );
        }

        var customer = customerStorage.findById(customerId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer negasit: " + customerId));

        var message = messageStorage.findById(messageId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesaj negasit: " + messageId));

        if (readMessageStorage.existsByMessage_IdAndCustomer_Id(messageId, customerId)) {
            return;
        }

        var readmes = new ReadMessage();
        readmes.setCustomer(customer);
        readmes.setMessage(message);
        readmes.setReadAt(Instant.now());

        readMessageStorage.save(readmes);
    }

    @Transactional
    public void markEngaged(long customerId, long messageId) {

        if (!messageDeliveryStorage.existsByMessage_IdAndCustomer_Id(messageId, customerId)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Message nu a fost livrat la customer: " + customerId
            );
        }

        var customer = customerStorage.findById(customerId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer negasit: " + customerId
            ));

        var message = messageStorage.findById(messageId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Message negasit: " + messageId
            ));

        if (messageEngagementStorage.existsByMessage_IdAndCustomer_Id(messageId, customerId)) {
            return;
        }

        var engagement = new MessageEngagement();
        engagement.setCustomer(customer);
        engagement.setMessage(message);
        engagement.setEngagedAt(Instant.now());

        messageEngagementStorage.save(engagement);
    }

    public ReadMessageStats getStats(long messageId) {
        long total = customerStorage.count();
        long delivered = messageDeliveryStorage.countByMessage_Id(messageId);
        long read = readMessageStorage.countByMessage_Id(messageId);
        long engaged = messageEngagementStorage.countByMessage_Id(messageId);

        return new ReadMessageStats(messageId, read, engaged, delivered, total);
    }

    @Transactional
    public void hideMessageForCustomer(long customerId, long messageId) {

        if (!messageDeliveryStorage.existsByMessage_IdAndCustomer_Id(messageId, customerId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Message nu a fost livrat la customer: " + customerId
            );
        }

        messageDeliveryStorage.hideForCustomer(messageId, customerId);
    }

    @Transactional
    public void markAllAsRead(long customerId) {
        var customer = customerStorage.findById(customerId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer negasit: " + customerId));

        var messages = messageStorage.findByActiveTrueOrderByIdDesc();

        for (var message : messages) {
            boolean delivered = messageDeliveryStorage.existsByMessage_IdAndCustomer_IdAndHiddenFalse(message.getId(), customerId);

            if (!delivered) {
                continue;
            }

            boolean alreadyRead = readMessageStorage.existsByMessage_IdAndCustomer_Id(message.getId(), customerId);

            if (alreadyRead) {
                continue;
            }

            var read = new ReadMessage();
            read.setCustomer(customer);
            read.setMessage(message);
            read.setReadAt(Instant.now());
            readMessageStorage.save(read);
        }
    }

    public String buildWeeklySlackReport() {
        Instant since = Instant.now().minus(Duration.ofDays(7));
        var messageIds = messageDeliveryStorage.findDeliveredMessageIdsSince(since);

        if (messageIds.isEmpty()) {
            return "Raport saptamanal: niciun mesaj nu a fost livrat in ultimele 7 zile.";
        }

        StringBuilder slackmsj = new StringBuilder("Raport saptamanal:\n");
        for (long messageId : messageIds) {
            var stats = getStats(messageId);
                slackmsj.append("Mesaj ")
                    .append(stats.messageId())
                    .append(": ")
                    .append(stats.read())
                    .append("/")
                    .append(stats.delivered())
                    .append(" customers au citit mesajul\n");
        }

        return slackmsj.toString();
    }

    public void postWeeklyReportToSlack() {
        slackService.post(buildWeeklySlackReport());
    }
}