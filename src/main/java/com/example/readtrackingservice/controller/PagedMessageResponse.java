package com.example.readtrackingservice.controller;

import java.util.List;

public record PagedMessageResponse(
        List<MessageStatus> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {}
