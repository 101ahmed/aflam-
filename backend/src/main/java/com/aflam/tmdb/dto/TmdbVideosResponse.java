package com.aflam.tmdb.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TmdbVideosResponse(
    @JsonProperty("results") List<VideoItem> results
) {
  public TmdbVideosResponse {
    if (results == null) {
      results = List.of();
    }
  }
}
