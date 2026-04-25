package com.example.readtrackingservice.controller;

public record ReadMessageStats(
    long messageId,
    long read,
    long engaged,
    long delivered,
    long totalCustomers
) {}