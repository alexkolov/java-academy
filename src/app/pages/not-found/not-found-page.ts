import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { UI_TEXT } from '../../core/ui-text';

@Component({
  selector: 'app-not-found-page',
  imports: [RouterLink],
  template: `
    <div class="prose">
      <h1>{{ text.notFound }}</h1>
      <p>{{ text.notFoundText }}</p>
      <a class="button" [routerLink]="['/']">{{ text.backHome }}</a>
    </div>
  `,
})
export default class NotFoundPage {
  protected readonly text = UI_TEXT;
}
