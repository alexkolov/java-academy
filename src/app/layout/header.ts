import { NgOptimizedImage } from '@angular/common';
import { Component, inject, input, model, output } from '@angular/core';
import { RouterLink } from '@angular/router';

import { CloudService } from '@app/core/cloud.service';
import { ThemeService } from '@app/core/theme.service';
import { UI_TEXT } from '@app/core/ui-text';

@Component({
  selector: 'app-header',
  imports: [NgOptimizedImage, RouterLink],
  host: { role: 'banner' },
  templateUrl: './header.html',
  styleUrl: './header.scss',
})
export class Header {
  protected readonly theme = inject(ThemeService);
  protected readonly cloud = inject(CloudService);
  readonly menuOpen = model(false);
  /** False while the course is closed (not signed in or not approved): no menu and no search. */
  readonly course = input(true);
  readonly searchRequested = output<void>();

  protected readonly text = UI_TEXT;
}
