package com.challenge.episodecatalog.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.challenge.episodecatalog.dto.ReportDTO;

@Service
public class ReportService {

    @Autowired
    private EpisodeService episodeService;

    public ReportDTO buildReport(int totalInputRecords, int totalOutputRecords) {
        ReportDTO report = new ReportDTO();
        report.setTotalInputRecords(totalInputRecords);
        report.setTotalOutputRecords(totalOutputRecords);
        report.setDiscardedEntries(episodeService.getDiscarded());
        report.setCorrectedEntries(episodeService.getCorrected());
        report.setDuplicatesDetected(episodeService.getDuplicates());
        return report;
    }

    public String generateReport(ReportDTO report) {
        return """
                # Data Quality Report

                ## Summary

                | Metric                | Value |
                |-----------------------|-------|
                | Total input records   | %03d  |
                | Total output records  | %03d  |
                | Discarded records     | %03d  |
                | Corrected records     | %03d  |
                | Duplicates detected   | %03d  |

                ## Deduplication Strategy

                The same episode may appear multiple times with variations in titles, dates, spacing, capitalization, or inconsistent season and episode numbering. 
                To handle this, a composite key approach was applied: each episode is assigned a key based on the fields that are available and valid,
                and episodes sharing the same key are treated as duplicates.
                
                ### Composite Keys

                Three key types are used depending on which fields are present:

                - **Key A** (season != 0 and episode != 0): `(SeriesName, SeasonNumber, EpisodeNumber)` - used when both season and episode numbers are known (neither is 0)
                - **Key B** (season == 0, episode != 0): `(SeriesName, EpisodeNumber, EpisodeTitle)` - used when the season number is missing (season == 0) but the episode number is known
                - **Key C** (episode == 0, season != 0): `(SeriesName, SeasonNumber, EpisodeTitle)` - used when the episode number is missing (episode == 0) but the season number is known

                All comparisons are normalized: trimmed, lowercased, and collapsed spaces. This ensures that variations like "Breaking Bad", "BREAKING BAD", 
                and "  breaking   bad  " are treated as the same series.

                ### Best Record Selection

                When two or more records share the same key, only one is kept. The selection follows
                this priority order:

                1. Valid Air Date over `"Unknown"`
                2. Known Episode Title over `"Untitled Episode"`
                3. Valid Season and Episode Number
                4. First record encountered if still tied
                """.formatted(
                report.getTotalInputRecords(),
                report.getTotalOutputRecords(),
                report.getDiscardedEntries(),
                report.getCorrectedEntries(),
                report.getDuplicatesDetected()
        );
    }
}
