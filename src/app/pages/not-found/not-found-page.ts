import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { UI_TEXT } from '@app/core/ui-text';

@Component({
  selector: 'app-not-found-page',
  imports: [RouterLink],
  templateUrl: './not-found-page.html',
})
export default class NotFoundPage {
  protected readonly text = UI_TEXT;
}
