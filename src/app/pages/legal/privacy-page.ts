import { Component, computed, effect, inject } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterLink } from '@angular/router';
import { SITE } from '../../core/site';
import { UI_TEXT } from '../../core/ui-text';

/**
 * Privacy policy. It describes what the site actually does – keep it in sync when adding anything
 * that loads external resources or stores data (see the sections on hosting, the code runner and storage).
 */
@Component({
  selector: 'app-privacy-page',
  imports: [RouterLink],
  templateUrl: './privacy-page.html',
  styleUrl: './legal.scss',
})
export default class PrivacyPage {
  private readonly title = inject(Title);

  protected readonly text = UI_TEXT;
  protected readonly site = SITE;
  protected readonly cloud = !!(SITE.cloud.url && SITE.cloud.key);
  protected readonly date = computed(() =>
    new Intl.DateTimeFormat('en', { dateStyle: 'long' }).format(Date.parse(SITE.privacyDate)),
  );

  constructor() {
    effect(() => this.title.setTitle(`${this.text.privacy} – ${this.text.appName}`));
  }
}
