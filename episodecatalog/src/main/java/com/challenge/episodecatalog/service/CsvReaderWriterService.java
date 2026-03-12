package com.challenge.episodecatalog.service;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.challenge.episodecatalog.entities.Episode;
import com.opencsv.CSVReader;

@Service
public class CsvReaderWriterService {
    
    public List<String[]> readFile(MultipartFile file) throws Exception {
        List<String[]> stringList = new ArrayList<>();
        try {
            CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));

            String[] line;
            line = reader.readNext(); // Skip header line
            while ((line = reader.readNext()) != null) {
                stringList.add(line);
            }

            reader.close();

            return stringList;
        } catch (Exception e) {
            throw new Exception("Error reading CSV file: " + e.getMessage());
        }
    };

    public String generateCsv(List<Episode> episodes) {
        StringBuilder sb = new StringBuilder();
        sb.append("Series Name;Season Number;Episode Number;Episode Title; Air Date\n");
        for (Episode episode : episodes) {
            sb.append(String.format("\"%s\";%d;%d;\"%s\";\"%s\"\n", 
                escape(episode.getSeriesName()),
                episode.getSeasonNumber(),
                episode.getEpisodeNumber(),
                escape(episode.getEpisodeTitle()),
                episode.getAirDate()
            ));
        }
        return sb.toString();
    }

    private String escape(String value) {
        return value == null ? "" : value.replace("\"", "\"\"");
    }


}
