import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { environment } from '../environment';
import type {
  MovieDetails,
  TmdbListResponse,
  TmdbVideosResponse,
} from '../models/movie.model';
import { I18nService } from './i18n.service';

@Injectable({ providedIn: 'root' })
export class MovieService {
  private readonly http = inject(HttpClient);
  private readonly i18n = inject(I18nService);
  private readonly base = environment.apiBase;

  private withLang(p: HttpParams) {
    return p.set('lang', this.i18n.lang());
  }

  popular(page = 1, sort = 'default') {
    const p = this.withLang(
      new HttpParams().set('page', String(page)).set('sort', sort),
    );
    return this.http.get<TmdbListResponse>(`${this.base}/movies/popular`, { params: p });
  }

  nowPlaying(page = 1, sort = 'default') {
    const p = this.withLang(
      new HttpParams().set('page', String(page)).set('sort', sort),
    );
    return this.http.get<TmdbListResponse>(`${this.base}/movies/now-playing`, {
      params: p,
    });
  }

  topRated(page = 1, sort = 'default') {
    const p = this.withLang(
      new HttpParams().set('page', String(page)).set('sort', sort),
    );
    return this.http.get<TmdbListResponse>(`${this.base}/movies/top-rated`, {
      params: p,
    });
  }

  search(q: string, page = 1, sort = 'default') {
    const p = this.withLang(
      new HttpParams().set('q', q).set('page', String(page)).set('sort', sort),
    );
    return this.http.get<TmdbListResponse>(`${this.base}/movies/search`, { params: p });
  }

  byId(id: number) {
    const p = this.withLang(new HttpParams());
    return this.http.get<MovieDetails>(`${this.base}/movies/${id}`, { params: p });
  }

  /**
   * توصيات TMDB للفيلم (أو باقي القائمة في وضع التجربة).
   */
  recommendations(id: number, page = 1, sort = 'default') {
    const p = this.withLang(
      new HttpParams().set('page', String(page)).set('sort', sort),
    );
    return this.http.get<TmdbListResponse>(`${this.base}/movies/${id}/recommendations`, {
      params: p,
    });
  }

  /** عروض دعائية ولقطات من TMDB (أو فيديو توضيحي في وضع التجربة). */
  videos(id: number) {
    return this.http.get<TmdbVideosResponse>(`${this.base}/movies/${id}/videos`);
  }
}
