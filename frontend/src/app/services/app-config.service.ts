import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { environment } from '../environment';

@Injectable({ providedIn: 'root' })
export class AppConfigService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiBase;

  /** لا يوجد مفتاح TMDB — نعرض قائمة تجريبية من الخادم */
  readonly demoMode = signal(false);
  readonly tmdbConfigured = signal(false);

  refresh(): void {
    this.http
      .get<{ tmdbConfigured: boolean; demoMode: boolean }>(`${this.base}/config`)
      .subscribe({
        next: (c) => {
          this.demoMode.set(Boolean(c.demoMode));
          this.tmdbConfigured.set(Boolean(c.tmdbConfigured));
        },
        error: () => {
          this.demoMode.set(false);
          this.tmdbConfigured.set(false);
        },
      });
  }
}
