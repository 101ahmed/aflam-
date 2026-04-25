package com.aflam.tmdb;

import static org.assertj.core.api.Assertions.assertThat;

import com.aflam.tmdb.dto.MovieListItem;
import com.aflam.tmdb.dto.TmdbListResponse;
import java.util.List;
import org.junit.jupiter.api.Test;

class MovieResultSorterTest {

  @Test
  void defaultOrEmptyLeavesOrder() {
    var one = m(1, "B", 3.0, "2010-01-01");
    var two = m(2, "A", 1.0, "2020-01-01");
    TmdbListResponse in = new TmdbListResponse(1, List.of(one, two), 1, 2);
    TmdbListResponse out = MovieResultSorter.apply(in, "default");
    assertThat(out.results()).map(MovieListItem::id).containsExactly(1, 2);
  }

  @Test
  void titleAscSorts() {
    var a = m(1, "Alpha", 1.0, "2000-01-01");
    var b = m(2, "Beta", 1.0, "2000-01-01");
    TmdbListResponse in = new TmdbListResponse(1, List.of(b, a), 1, 2);
    TmdbListResponse out = MovieResultSorter.apply(in, "title_asc");
    assertThat(out.results()).map(MovieListItem::id).containsExactly(1, 2);
  }

  @Test
  void ratingDescSorts() {
    var high = m(1, "X", 9.0, "2000-01-01");
    var low = m(2, "Y", 1.0, "2000-01-01");
    TmdbListResponse in = new TmdbListResponse(1, List.of(low, high), 1, 2);
    TmdbListResponse out = MovieResultSorter.apply(in, "rating_desc");
    assertThat(out.results()).map(MovieListItem::id).containsExactly(1, 2);
  }

  private static MovieListItem m(int id, String title, double v, String date) {
    return new MovieListItem(
        id,
        title,
        "ov",
        null,
        null,
        date,
        v
    );
  }
}
