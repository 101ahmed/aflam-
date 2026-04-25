package com.aflam.tmdb.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MovieDetails(
    int id,
    String title,
    String overview,
    @JsonProperty("poster_path") String posterPath,
    @JsonProperty("backdrop_path") String backdropPath,
    @JsonProperty("release_date") String releaseDate,
    @JsonProperty("vote_average") double voteAverage,
    int runtime,
    String tagline,
    @JsonProperty("genres") List<GenreItem> genres
) {
  public MovieDetails {
    if (genres == null) {
      genres = java.util.List.of();
    }
  }
}
