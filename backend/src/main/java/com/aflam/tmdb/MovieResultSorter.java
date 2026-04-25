package com.aflam.tmdb;

import com.aflam.tmdb.dto.MovieListItem;
import com.aflam.tmdb.dto.TmdbListResponse;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * ترتيب نتائج الصفحة الحالية (شائع، بحث، أو تجريبي).
 */
public final class MovieResultSorter {

  private MovieResultSorter() {
  }

  public static TmdbListResponse apply(TmdbListResponse in, String sort) {
    if (in == null || in.results() == null || in.results().isEmpty()) {
      return in;
    }
    if (sort == null || sort.isBlank() || "default".equalsIgnoreCase(sort)) {
      return in;
    }
    String key = sort.trim().toLowerCase(Locale.ROOT);
    Comparator<MovieListItem> cmp = comparator(key);
    if (cmp == null) {
      return in;
    }
    List<MovieListItem> sorted = new ArrayList<>(in.results());
    sorted.sort(cmp);
    return new TmdbListResponse(
        in.page(),
        sorted,
        in.totalPages(),
        in.totalResults()
    );
  }

  private static Comparator<MovieListItem> comparator(String key) {
    return switch (key) {
      case "title_asc" -> Comparator.comparing(
          MovieListItem::title, Comparator.nullsLast(String::compareToIgnoreCase)
      );
      case "title_desc" -> Comparator.comparing(
          MovieListItem::title, Comparator.nullsLast(String::compareToIgnoreCase)
      ).reversed();
      case "date_asc" -> Comparator.comparing(
          MovieListItem::releaseDate, Comparator.nullsLast(Comparator.naturalOrder())
      );
      case "date_desc" -> Comparator.comparing(
          MovieListItem::releaseDate, Comparator.nullsLast(Comparator.naturalOrder())
      ).reversed();
      case "rating_asc" -> Comparator.comparingDouble(MovieListItem::voteAverage);
      case "rating_desc" -> Comparator.comparingDouble(MovieListItem::voteAverage).reversed();
      default -> null;
    };
  }
}
