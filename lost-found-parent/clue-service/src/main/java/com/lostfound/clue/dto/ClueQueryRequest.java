package com.lostfound.clue.dto;

public record ClueQueryRequest(
        long page,
        long size,
        String keyword,
        String location,
        String clueType,
        String category,
        String status,
        boolean mineOnly
) {
}
