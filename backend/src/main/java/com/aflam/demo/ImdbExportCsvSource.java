package com.aflam.demo;

import com.aflam.tmdb.dto.GenreItem;
import com.aflam.tmdb.dto.MovieDetails;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * يحمّل تصدير IMDb: يجرب {@code data/imdb_v1.csv} ثم {@code data/imdb_v3.csv}.
 * تنسيق v1: أعمدة مثل <code>position</code>، <code>const</code>،
 * <code>Release Date (month/day/year)</code>. تنسيق v3: <code>Position</code>،
 * <code>Const</code>، <code>Release Date</code>.
 */
@Component
public class ImdbExportCsvSource {

  private static final Logger log = LoggerFactory.getLogger(ImdbExportCsvSource.class);
  private static final String[] CANDIDATES = { "data/imdb_v1.csv", "data/imdb_v3.csv" };

  private final List<MovieDetails> movies;
  private final String loadedFrom;

  public ImdbExportCsvSource() {
    var pair = tryLoad();
    this.movies = pair.movies;
    this.loadedFrom = pair.source;
    if (!movies.isEmpty()) {
      log.info("Loaded {} title(s) from IMDb export: {}", movies.size(), loadedFrom);
    }
  }

  public List<MovieDetails> getMovies() {
    return movies;
  }

  public String getLoadedFrom() {
    return loadedFrom;
  }

  private static final class LoadResult {
    final List<MovieDetails> movies;
    final String source;

    LoadResult(List<MovieDetails> movies, String source) {
      this.movies = movies;
      this.source = source;
    }
  }

  private static LoadResult tryLoad() {
    for (String path : CANDIDATES) {
      var res = new ClassPathResource(path);
      if (!res.exists()) {
        continue;
      }
      try (Reader reader = new InputStreamReader(res.getInputStream(), StandardCharsets.UTF_8)) {
        CSVFormat format = CSVFormat.DEFAULT.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            .setIgnoreEmptyLines(true)
            .setIgnoreHeaderCase(true)
            .build();
        List<MovieDetails> out = new ArrayList<>();
        for (CSVRecord rec : format.parse(reader)) {
          try {
            MovieDetails m = mapRow(rec);
            if (m != null) {
              out.add(m);
            }
          } catch (Exception e) {
            log.debug("Skip CSV row: {}", e.getMessage());
          }
        }
        if (!out.isEmpty()) {
          return new LoadResult(List.copyOf(out), path);
        }
      } catch (Exception e) {
        log.warn("Failed to read {}: {}", path, e.getMessage());
      }
    }
    return new LoadResult(List.of(), "none");
  }

  private static MovieDetails mapRow(CSVRecord rec) {
    String pos = any(rec, "position", "Position");
    if (pos.isBlank()) {
      return null;
    }
    int id = Integer.parseInt(pos.trim());
    String imdb = any(rec, "const", "Const");
    String title = any(rec, "Title", "title");
    if (title.isBlank()) {
      return null;
    }
    String desc = any(rec, "Description", "description");
    double rating = parseDouble(any(rec, "IMDb Rating", "Imdb rating"), 0.0);
    int runtime = (int) parseDouble(any(rec, "Runtime (mins)", "Runtime (mins)"), 0);
    String year = any(rec, "Year", "year");
    String rel = any(
        rec,
        "Release Date (month/day/year)",
        "Release Date",
        "Release date"
    );
    if (rel.isBlank() && !year.isBlank()) {
      rel = year.trim() + "-01-01";
    }
    String directors = any(rec, "Directors", "directors");
    String genreStr = any(rec, "Genres", "genres");
    List<GenreItem> genres = mapGenres(genreStr);
    String overview = desc.isBlank()
        ? ("فيلم من ملف IMDb. المعرف: " + imdb)
        : (desc + "\n\n(IMDb: " + imdb + ")");
    String tagline = directors.isBlank() ? ("IMDb " + imdb) : directors;
    return new MovieDetails(
        id,
        title,
        overview,
        null,
        null,
        releaseDate(rel, year),
        rating,
        runtime,
        tagline,
        genres
    );
  }

  private static String releaseDate(String rel, String year) {
    if (rel != null && !rel.isBlank()) {
      return rel.trim();
    }
    if (year != null && !year.isBlank()) {
      return year.trim() + "-01-01";
    }
    return "1970-01-01";
  }

  private static String any(CSVRecord rec, String... names) {
    for (String want : names) {
      for (String key : rec.getParser().getHeaderNames()) {
        if (key != null && want.trim().equalsIgnoreCase(key.trim())) {
          String v = rec.get(key);
          if (v != null && !v.isBlank()) {
            return v.trim();
          }
        }
      }
    }
    for (String want : names) {
      if (rec.isMapped(want)) {
        String v = rec.get(want);
        if (v != null && !v.isBlank()) {
          return v.trim();
        }
      }
    }
    return "";
  }

  private static double parseDouble(String s, double def) {
    if (s == null || s.isBlank()) {
      return def;
    }
    try {
      return Double.parseDouble(s.replace(',', '.').trim());
    } catch (NumberFormatException e) {
      return def;
    }
  }

  private static List<GenreItem> mapGenres(String raw) {
    if (raw == null || raw.isBlank()) {
      return List.of(new GenreItem(1, "فيلم"));
    }
    String[] parts = raw.split(",");
    List<GenreItem> g = new ArrayList<>();
    int i = 0;
    for (String p : parts) {
      String name = p.trim();
      if (!name.isEmpty()) {
        g.add(new GenreItem(1000 + (i++), name));
      }
    }
    return g.isEmpty() ? List.of(new GenreItem(1, "فيلم")) : List.copyOf(g);
  }
}
