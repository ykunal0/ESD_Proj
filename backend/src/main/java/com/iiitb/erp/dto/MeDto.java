package com.iiitb.erp.dto;

/** The logged-in user. role is "ADMIN" (outreach employee) or "USER" (student). */
public record MeDto(String email, String name, String role) {
}
