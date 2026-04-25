package com.example.readtrackingservice.controller;

import jakarta.validation.constraints.NotBlank;

public record CreateMessageRequest(
    @NotBlank String title,
    @NotBlank String body
) {}