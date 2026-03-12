package com.challenge.episodecatalog.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.challenge.episodecatalog.entities.Episode;

@Service
public class EpisodeService {
   
    private int discarded = 0;
    private int corrected = 0;
    private int duplicates = 0;

    public List<Episode> convertToEpisodeList(List<String[]> rawRows){
        List<Episode> episodeList = new java.util.ArrayList<>();
        
        for (String[] fields : rawRows) {
            String[] line = Arrays.copyOf(fields, 5); //Ensure we have exactly 5 fields

            Episode episode = new Episode();
            if (line[0] == null || line[0].isEmpty()) {
                discarded++;
                continue;
            }

            episode.setSeriesName(normalize(line[0]));
            episode.setSeasonNumber(parseNumber(line[1]));
            episode.setEpisodeNumber(parseNumber(line[2]));
            episode.setEpisodeTitle(line[3] == null || line[3].isEmpty() ? "Untitled Episode" : normalize(line[3]));
            episode.setAirDate(parseDate(line[4]));


            if (episode.getEpisodeNumber() == 0 && episode.getEpisodeTitle().equals("Untitled Episode") 
                && episode.getAirDate().equals("Unknown")) {
                    discarded++;
                    continue;
            }

            episodeList.add(episode);
        }

        return episodeList;


    }
    
    public int parseNumber(String numberStr) {

        if (numberStr == null || numberStr.isEmpty()) {
            corrected++;
            return 0;
        }

        try {
            int number = Integer.parseInt(numberStr);

            if (number < 0) {
                corrected++;
                return 0;
            }

            return number;

        } catch (NumberFormatException e) {
            corrected++;
            return 0;
        }
    };

    public String parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            corrected++;
            return "Unknown";
        }

        try {
            LocalDate.parse(dateStr.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            return dateStr.trim();
        } catch (DateTimeParseException e ) {
            corrected++;
            return "Unknown";
        }

    }

    public List<Episode> deduplicate(List<Episode> episodes) {
        Map<String, Episode> episodeMap = new LinkedHashMap<>();
        for (Episode episode : episodes) {
            String key = buildKey(episode);
            if (episodeMap.containsKey(key)) {
                Episode existingEp = episodeMap.get(key);
                episodeMap.put(key, keepTheBest(existingEp, episode));
                duplicates++;
            } else {
                episodeMap.put(key, episode);
            }
        }
        return new ArrayList<>(episodeMap.values())
                .stream()
                .sorted(Comparator
                        .comparing(Episode::getSeriesName)
                        .thenComparingInt(Episode::getSeasonNumber)
                        .thenComparingInt(Episode::getEpisodeNumber))
                .toList();
            
    }

    public String buildKey(Episode episode) {
        String series = normalizeComparison(episode.getSeriesName());
        int season = episode.getSeasonNumber();
        int epNumber = episode.getEpisodeNumber();
        String epTitle = normalizeComparison(episode.getEpisodeTitle());

        if (season != 0 && epNumber != 0) {
            return "A|" + series + "|" + season + "|" + epNumber;    
        } else if (season == 0 && epNumber != 0) {
            return "B|" + series + "|" + epNumber + "|" + epTitle;
        } else {
            return "C|" + series + "|" + season + "|" + epTitle;
        }
    }

    public Episode keepTheBest(Episode prev, Episode curr) {
        if (prev.getAirDate().equals("Unknown") && !curr.getAirDate().equals("Unknown")) {
            return curr;
        } else if (!prev.getAirDate().equals("Unknown") && curr.getAirDate().equals("Unknown")) {
            return prev;
        } else if (prev.getEpisodeTitle().equals("Untitled Episode") && !curr.getEpisodeTitle().equals("Untitled Episode")) {
            return curr;
        } else if (!prev.getEpisodeTitle().equals("Untitled Episode") && curr.getEpisodeTitle().equals("Untitled Episode")) {
            return prev;
        } else if (prev.getSeasonNumber() == 0 && prev.getEpisodeNumber() == 0 && curr.getSeasonNumber() != 0 && curr.getEpisodeNumber() != 0) {
            return curr;
        } else if (prev.getSeasonNumber() != 0 && prev.getEpisodeNumber() != 0 && curr.getSeasonNumber() == 0 && curr.getEpisodeNumber() == 0) {
            return prev;
        } else {
            return prev;
        }
    }

    // "Inconsistent capitalization" is normalized to sentence case
    // (first letter capitalized, rest lowercase) e.g. "BREAKING BAD" → "Breaking bad"
    public String normalize(String input) {
        input = clean(input);
        return Character.toUpperCase(input.charAt(0)) + input.substring(1);
    }

    public String normalizeComparison(String input) {
       return clean(input);
    };

    private String clean(String input) {
        if (input == null) return "";
        return input.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    public int getDiscarded() {
        return discarded;
    }
    public int getCorrected() {
        return corrected;
    }
    public int getDuplicates() {
        return duplicates;
    }
    
}
