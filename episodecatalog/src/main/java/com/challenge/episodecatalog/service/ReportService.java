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

                Episodes are considered duplicates based on three composite keys:

                - **Key A** (season != 0 AND episode != 0): `(SeriesName, SeasonNumber, EpisodeNumber)`
                - **Key B** (season == 0, episode != 0): `(SeriesName, EpisodeNumber, EpisodeTitle)`
                - **Key C** (episode == 0, season != 0): `(SeriesName, SeasonNumber, EpisodeTitle)`

                All comparisons are normalized: trimmed, lowercased, and collapsed spaces.

                When duplicates are found, the best record is kept using this priority:
                1. Valid Air Date over Unknown
                2. Known Episode Title over Untitled Episode
                3. Valid Season AND Episode Number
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
