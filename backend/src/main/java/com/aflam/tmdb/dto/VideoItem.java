package com.aflam.tmdb.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VideoItem(
    @JsonProperty("key") String key,
    @JsonProperty("site") String site,
    @JsonProperty("name") String name,
    @JsonProperty("type") String type
) {
}
