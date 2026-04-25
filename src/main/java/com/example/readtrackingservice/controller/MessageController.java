package com.example.readtrackingservice.controller;

import com.example.readtrackingservice.service.MessageService;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping("/messages")
    public CreateMessageResponse createMessage(@Valid @RequestBody CreateMessageRequest req) {
        return messageService.createMessageAndDeliverToAll(req);
    }

    @GetMapping("/customers/{customerId}/messages")
    public PagedMessageResponse list(@PathVariable long customerId,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "2") int size) {
        return messageService.listMessagesForCustomer(customerId, page, size);
    }

    @PostMapping("/customers/{customerId}/messages/{messageId}/read")
    public void markRead(@PathVariable long customerId, @PathVariable long messageId) {
        messageService.markRead(customerId, messageId);
    }

    @PostMapping("/customers/{customerId}/messages/{messageId}/engage")
    public void markEngaged(@PathVariable long customerId, @PathVariable long messageId) {
        messageService.markEngaged(customerId, messageId);
    }

    @GetMapping("/messages/{messageId}/stats")
    public ReadMessageStats stats(@PathVariable long messageId) {
        return messageService.getStats(messageId);
    }

    @PostMapping("/customers/{customerId}/messages/{messageId}/hide")
    public void hideMessage(@PathVariable long customerId,
                            @PathVariable long messageId) {
        messageService.hideMessageForCustomer(customerId, messageId);
    }

    @PostMapping("/customers/{customerId}/messages/read-all")
    public void markAllAsRead(@PathVariable long customerId) {
        messageService.markAllAsRead(customerId);
    }

    @PostMapping("/reports/weekly/slack")
    public void weeklyReportToSlack() {
        messageService.postWeeklyReportToSlack();
    }
}