package com.example.readtrackingservice.controller;

public record CreateMessageResponse(
    long messageId,
    long delivered
) {}