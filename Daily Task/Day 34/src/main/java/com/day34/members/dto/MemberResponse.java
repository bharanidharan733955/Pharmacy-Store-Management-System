package com.day34.members.dto;

public record MemberResponse(
        Long id,
        String name,
        String email,
        String membershipType,
        Integer age,
        boolean active
) {
}
