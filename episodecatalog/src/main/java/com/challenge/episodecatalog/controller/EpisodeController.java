package com.challenge.episodecatalog.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.challenge.episodecatalog.dto.ReportDTO;
import com.challenge.episodecatalog.entities.Episode;
import com.challenge.episodecatalog.service.CsvReaderWriterService;
import com.challenge.episodecatalog.service.EpisodeService;
import com.challenge.episodecatalog.service.ReportService;
import com.challenge.episodecatalog.service.ZipService;

@RestController
@RequestMapping("/episodes")
public class EpisodeController {

    @Autowired
    private CsvReaderWriterService csvReaderWriterService;
    
    @Autowired
    private EpisodeService episodeService;

    @Autowired
    private ReportService reportService;

    @Autowired
    private ZipService zipService;

    @PostMapping("check-file")
    public ResponseEntity<byte[]> checkFile(@RequestParam("file") MultipartFile file) {
        try {
            List<String[]> rawRows = csvReaderWriterService.readFile(file);
            List<Episode> episodeList = episodeService.convertToEpisodeList(rawRows);
            List<Episode> episodeListCleaned = episodeService.deduplicate(episodeList);
            ReportDTO reportDTO = reportService.buildReport(rawRows.size(), episodeListCleaned.size());

            String csv = csvReaderWriterService.generateCsv(episodeListCleaned);
            String report = reportService.generateReport(reportDTO);

            byte[] zip = zipService.buildZip(csv, report);

            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"output.zip\"")
                .contentType(MediaType.parseMediaType("application/zip"))
                .body(zip);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
