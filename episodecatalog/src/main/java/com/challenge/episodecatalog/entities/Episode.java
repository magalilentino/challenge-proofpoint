package com.challenge.episodecatalog.entities;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Episode {
    private String seriesName; 
    private int seasonNumber; 
    private int episodeNumber; 
    private String episodeTitle; 
    private String airDate; 

}
