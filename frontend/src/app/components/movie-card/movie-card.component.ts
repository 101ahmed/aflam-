import { Component, Input, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import type { MovieListItem } from '../../models/movie.model';
import { I18nService } from '../../services/i18n.service';
import { posterUrl } from '../../util/image-url';
import { FavoritesService } from '../../services/favorites.service';
import { TranslatePipe } from '../../pipes/translate.pipe';

@Component({
  selector: 'app-movie-card',
  imports: [RouterLink, TranslatePipe],
  templateUrl: './movie-card.component.html',
  styleUrl: './movie-card.component.css',
})
export class MovieCardComponent {
  private readonly favorites = inject(FavoritesService);
  private readonly i18n = inject(I18nService);

  @Input({ required: true }) movie!: MovieListItem;

  poster(): string | null {
    return posterUrl(this.movie.poster_path, 'w342');
  }

  year(): string {
    this.i18n.lang();
    return this.movie.release_date?.slice(0, 4) ?? this.i18n.t('common.dash');
  }

  isFav(): boolean {
    return this.favorites.has(this.movie.id);
  }

  toggleFav(ev: Event): void {
    ev.preventDefault();
    ev.stopPropagation();
    this.favorites.toggle(this.movie.id);
  }
}
