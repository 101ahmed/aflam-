export interface MovieListItem {
  id: number;
  title: string;
  overview: string;
  poster_path: string | null;
  backdrop_path: string | null;
  release_date: string;
  vote_average: number;
}

export interface TmdbListResponse {
  page: number;
  results: MovieListItem[];
  total_pages: number;
  total_results: number;
}

export interface GenreItem {
  id: number;
  name: string;
}

export interface MovieDetails {
  id: number;
  title: string;
  overview: string;
  poster_path: string | null;
  backdrop_path: string | null;
  release_date: string;
  vote_average: number;
  runtime: number;
  tagline: string;
  genres: GenreItem[];
}

/** TMDB /movie/{id}/videos */
export interface VideoItem {
  key: string;
  site: string;
  name: string;
  type: string;
}

export interface TmdbVideosResponse {
  results: VideoItem[];
}
