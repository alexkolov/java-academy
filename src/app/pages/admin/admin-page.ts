import { Component, computed, effect, inject, linkedSignal, resource, signal } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterLink } from '@angular/router';
import { AdminStats, CloudService } from '@app/core/cloud.service';
import { AdminInvites } from './admin-invites';
import { AdminMembers } from './admin-members';
import { AdminTestAccount } from './admin-test-account';
import { SITE } from '@app/core/site';
import { UI_TEXT } from '@app/core/ui-text';

const APPS = [{ id: SITE.storagePrefix, label: SITE.name }];
const RANGES = [7, 30, 90];

const TEXT = {
  en: {
    title: 'Dashboard',
    noAccess: 'This page is for admins only. Sign in with an admin account.',
    toAccount: 'Go to account page',
    site: 'Site',
    range: 'Period',
    days: (n: number) => `${n} days`,
    loading: 'Loading numbers …',
    failed: 'The numbers could not be loaded:',
    views: 'Page views',
    today: 'today',
    signedIn: 'Signed in',
    anonymous: 'Not signed in',
    share: (p: number) => `${p}% signed in`,
    accounts: 'Accounts',
    newAccounts: (n: number) => `${n} new in this period`,
    activeUsers: 'Active accounts',
    activeHint: 'with a page view in this period',
    activeWeek: (n: number) => `${n} signed in during the last 7 days`,
    providers: (google: number, github: number, email: number) =>
      `Google ${google} · GitHub ${github} · email ${email}`,
    learners: 'Progress saved in the cloud',
    completed: (n: number) => `${n} completed lessons`,
    certificates: (n: number) => `${n} certificates`,
    perDay: 'Page views per day',
    asTable: 'As a table',
    day: 'Day',
    total: 'Total',
    topPages: 'Most visited pages',
    page: 'Page',
    none: 'No page views in this period yet.',
    note: 'Counted without cookies or a visitor ID – views from localhost are not counted.',
    chartLabel: (total: number, days: number) =>
      `${total} page views in ${days} days, per day split by signed in and not signed in`,
  },
};

const CHART = { height: 160, bar: 14, gap: 4 };

/** Member approval and visitor statistics for admins (Supabase function admin_stats). Not linked for anyone else. */
@Component({
  selector: 'app-admin-page',
  imports: [RouterLink, AdminMembers, AdminInvites, AdminTestAccount],
  templateUrl: './admin-page.html',
  styleUrl: './admin-page.scss',
})
export default class AdminPage {
  private readonly title = inject(Title);
  protected readonly cloud = inject(CloudService);
  protected readonly t = computed(() => TEXT.en);
  protected readonly apps = APPS;
  protected readonly ranges = RANGES;
  /** Starts with the Academy this page belongs to; both are in the same Supabase project. */
  protected readonly app = linkedSignal(() => SITE.storagePrefix);
  protected readonly range = signal(30);
  protected readonly hovered = signal<number | null>(null);
  protected readonly isOwnSite = computed(() => this.app() === SITE.storagePrefix);

  protected readonly stats = resource({
    params: () => (this.cloud.isAdmin() ? { app: this.app(), days: this.range() } : undefined),
    loader: ({ params }) => this.cloud.adminStats(params.app, params.days),
  });
  protected readonly errorText = computed(() => {
    const error = this.stats.error() as { message?: string } | undefined;
    return error?.message ?? String(error ?? '');
  });

  /** Stacked bars per day: anonymous at the base, signed-in on top, 2px gap between the segments. */
  protected readonly chart = computed(() => {
    const daily = this.stats.value()?.daily ?? [];
    if (!daily.length) return null;
    const { height, bar, gap } = CHART;
    const step = bar + gap;
    const max = Math.max(1, ...daily.map((d) => d.signedIn + d.anonymous));
    const scale = (value: number) => (value / max) * (height - 4);
    const bars = daily.map((d, i) => {
      const x = i * step + gap / 2;
      const anonymousH = scale(d.anonymous);
      const signedInH = scale(d.signedIn);
      const anonymousTop = height - anonymousH;
      const spacer = anonymousH > 0 && signedInH > 0 ? 2 : 0;
      return {
        day: d.day,
        x,
        label: this.dayLabel(d.day),
        values: d,
        anonymous: { h: anonymousH, d: barPath(x, anonymousTop, bar, anonymousH, signedInH === 0) },
        signedIn: {
          h: signedInH,
          d: barPath(x, anonymousTop - spacer - signedInH, bar, signedInH, true),
        },
      };
    });
    const width = daily.length * step;
    const last = daily.length - 1;
    const ticks = [0, Math.floor(last / 2), last]
      .filter((i, index, all) => all.indexOf(i) === index)
      .map((i) => ({
        x: i === 0 ? 0 : i === last ? width : bars[i].x + bar / 2,
        anchor: i === 0 ? 'start' : i === last ? 'end' : 'middle',
        label: this.dayLabel(daily[i].day),
      }));
    return { width, height, step, max, bars, ticks };
  });

  constructor() {
    effect(() => this.title.setTitle(`${this.t().title} – ${UI_TEXT.appName}`));
  }

  protected share(stats: AdminStats): number {
    return stats.views.total ? Math.round((stats.views.signedIn / stats.views.total) * 100) : 0;
  }

  protected format(value: number): string {
    return new Intl.NumberFormat('en').format(value);
  }

  protected dayLabel(day: string): string {
    return new Intl.DateTimeFormat('en', {
      day: 'numeric',
      month: 'short',
      timeZone: 'UTC',
    }).format(Date.parse(day));
  }
}

/** A bar segment; only the topmost segment of a stack gets the 4px rounded data end. */
function barPath(x: number, y: number, width: number, height: number, roundTop: boolean): string {
  const r = roundTop ? Math.min(4, height, width / 2) : 0;
  return [
    `M${x},${y + height}`,
    `V${y + r}`,
    r ? `Q${x},${y} ${x + r},${y}` : '',
    `H${x + width - r}`,
    r ? `Q${x + width},${y} ${x + width},${y + r}` : '',
    `V${y + height}`,
    'Z',
  ].join(' ');
}
