package com.challenge.episodecatalog.service;

import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.challenge.episodecatalog.entities.Episode;
import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

@Service
public class CsvReaderWriterService {
    
    public List<String[]> readFile(MultipartFile file) throws Exception {
        String content = new String(file.getBytes(), StandardCharsets.UTF_8);

        // detect separator from the first line
        String firstLine = content.lines().findFirst().orElse("");
        char separator = firstLine.contains(";") ? ';' : ',';

        CSVParser parser = new CSVParserBuilder()
                .withSeparator(separator)
                .build();

        try (CSVReader reader = new CSVReaderBuilder(new StringReader(content))
                .withCSVParser(parser)
                .build()) {

            List<String[]> stringList = new ArrayList<>();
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
