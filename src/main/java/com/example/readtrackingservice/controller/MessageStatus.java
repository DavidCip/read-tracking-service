package com.example.readtrackingservice.controller;

public record MessageStatus(
    long id,
    String title,
    String body,
    boolean read
) {}