import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { LANGS } from '../../i18n/lang';
import type { Lang } from '../../i18n/lang';
import { TranslatePipe } from '../../pipes/translate.pipe';
import { I18nService } from '../../services/i18n.service';

@Component({
  selector: 'app-header',
  imports: [RouterLink, RouterLinkActive, FormsModule, TranslatePipe],
  templateUrl: './header.component.html',
  styleUrl: './header.component.css',
})
export class HeaderComponent implements OnInit {
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  readonly i18n = inject(I18nService);
  readonly langOptions = LANGS;

  searchText = '';

  setLanguage(code: string): void {
    if (code === 'ar' || code === 'en' || code === 'fr') {
      this.i18n.setLang(code as Lang);
    }
  }

  ngOnInit(): void {
    this.route.queryParamMap.subscribe((p) => {
      this.searchText = p.get('q') ?? '';
    });
  }

  onSearchSubmit(): void {
    const m = this.route.snapshot.queryParamMap;
    const sort = m.get('sort')?.trim() || 'default';
    const sortParam = sort !== 'default' ? sort : null;
    const q = this.searchText.trim();
    if (q) {
      void this.router.navigate(['/'], {
        queryParams: { q, page: null, sort: sortParam, list: null },
      });
    } else {
      void this.router.navigate(['/'], {
        queryParams: { q: null, page: null, sort: sortParam },
      });
    }
  }
}
