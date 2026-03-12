package com.challenge.episodecatalog.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportDTO {
    private int totalInputRecords;
    private int totalOutputRecords;
    private int discardedEntries;
    private int correctedEntries;
    private int duplicatesDetected;
}
