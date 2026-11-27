import { Component, effect, inject } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { SITE } from '../../core/site';
import { UI_TEXT } from '../../core/ui-text';

/** Imprint (§ 5 DDG). The operator's details live in core/site.ts. */
@Component({
  selector: 'app-imprint-page',
  template: `
    <div class="prose legal">
      <h1>{{ text.imprint }}</h1>
      <h2>Information according to § 5 DDG (German Digital Services Act)</h2>
      <address>
        {{ operator.name }}<br />
        {{ operator.street }}<br />
        {{ operator.city }}<br />
        {{ operator.country }}
      </address>

      <h2>Contact</h2>
      <p>Email: {{ operator.email }}</p>

      <h2>Responsible for the content according to § 18 (2) MStV</h2>
      <p>{{ operator.name }}, address as above.</p>

      <h2>Liability for links</h2>
      <p>
        This site links to external websites. We have no influence on their content; their providers are responsible for
        it. If we learn of a legal violation on a linked page, we will remove the link.
      </p>
    </div>
  `,
  styleUrl: './legal.scss',
})
export default class ImprintPage {
  private readonly title = inject(Title);

  protected readonly text = UI_TEXT;
  protected readonly operator = SITE.operator;

  constructor() {
    effect(() => this.title.setTitle(`${this.text.imprint} – ${this.text.appName}`));
  }
}
