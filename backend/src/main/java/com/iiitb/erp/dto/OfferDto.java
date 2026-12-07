package com.iiitb.erp.dto;

import java.math.BigDecimal;

/** One offer of an organisation, with how many applied and how many were selected. */
public record OfferDto(Integer id,
                       String profile,
                       String description,
                       Integer intake,
                       BigDecimal minimumGrade,
                       int applied,
                       int selected) {
}
