import { Component, DestroyRef, inject, OnInit } from '@angular/core';
import { takeUntilDestroyed, toObservable } from '@angular/core/rxjs-interop';
import { Title } from '@angular/platform-browser';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { filter, merge } from 'rxjs';
import { HeaderComponent } from './components/header/header.component';
import { I18nService } from './services/i18n.service';
import { AppConfigService } from './services/app-config.service';
import { TranslatePipe } from './pipes/translate.pipe';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, HeaderComponent, TranslatePipe],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
})
export class AppComponent implements OnInit {
  readonly config = inject(AppConfigService);
  private readonly router = inject(Router);
  private readonly title = inject(Title);
  private readonly i18n = inject(I18nService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly lang$ = toObservable(this.i18n.lang);

  ngOnInit(): void {
    this.config.refresh();
    merge(
      this.router.events.pipe(
        filter((e): e is NavigationEnd => e instanceof NavigationEnd),
      ),
      this.lang$,
    )
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.syncDocumentTitle());
    this.syncDocumentTitle();
  }

  /**
   * صفحة الفيلم تضبط العنوان عند التحميل؛ هنا نضبط الرئيسية والمفضلة فقط.
   */
  private syncDocumentTitle(): void {
    const path = this.router.url.split('?')[0];
    if (path.startsWith('/movie/')) {
      return;
    }
    const child = this.router.routerState.snapshot.root.firstChild;
    const key = child?.data['pageTitleKey'] as string | undefined;
    if (key) {
      this.title.setTitle(this.i18n.t(key));
    } else {
      this.title.setTitle(this.i18n.t('app.htmlTitle'));
    }
  }
}
