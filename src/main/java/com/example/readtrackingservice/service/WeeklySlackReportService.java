package com.example.readtrackingservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class WeeklySlackReportService {

    private final MessageService messageService;
    private final boolean reportEnabled;

    public WeeklySlackReportService(MessageService messageService,
                                    @Value("${report.enabled:true}") boolean reportEnabled) {
        this.messageService = messageService;
        this.reportEnabled = reportEnabled;
    }

    @Scheduled(cron = "0 0 9 * * MON")
    public void sendWeeklyReport() {

        if (!reportEnabled)
            return;

        messageService.postWeeklyReportToSlack();
    }
}