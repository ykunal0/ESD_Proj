package com.iiitb.erp.dto;

/** Status filter of the history page. A wrong value (?status=HIRED) becomes a 400. */
public enum PlacementStatus {
    ALL, PLACED, UNPLACED
}
