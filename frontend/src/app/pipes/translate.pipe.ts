import { Pipe, PipeTransform, inject } from '@angular/core';
import { I18nService } from '../services/i18n.service';

/** Usage: `{{ 'nav.home' | t }}` or `{{ 'home.pageOf' | t: { page: 2, total: 10 } }}` */
@Pipe({
  name: 't',
  pure: false,
  standalone: true,
})
export class TranslatePipe implements PipeTransform {
  private readonly i18n = inject(I18nService);

  transform(
    key: string,
    params?: Record<string, string | number> | null,
  ): string {
    this.i18n.lang();
    if (!key) {
      return '';
    }
    return this.i18n.t(key, params ?? undefined);
  }
}
