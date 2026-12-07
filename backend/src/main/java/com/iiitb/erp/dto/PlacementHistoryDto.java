package com.iiitb.erp.dto;

import java.util.List;

/** History list plus the summary strip (computed over the filtered rows). */
public record PlacementHistoryDto(int total,
                                  int placed,
                                  int unplaced,
                                  double placementPercent,
                                  List<PlacementHistoryRowDto> rows) {
}
