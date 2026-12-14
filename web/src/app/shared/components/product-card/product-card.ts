import {
  Component,
  ElementRef,
  Injector,
  Signal,
  afterNextRender,
  computed,
  inject,
  input,
  output,
  signal,
  viewChild,
} from '@angular/core';
import { RouterLink } from '@angular/router';
import { Product } from '../../../core/models/product.model';
import { Card } from '../card/card';

let nextId = 0;

@Component({
  selector: 'app-product-card',
  imports: [Card, RouterLink],
  templateUrl: './product-card.html',
  styleUrl: './product-card.scss',
})
export class ProductCard {
  product = input.required<Product>();

  pauseToggle = output<void>();
  deleteRequested = output<void>();

  protected readonly confirmingDelete = signal(false);
  protected readonly confirmQuestionId = `delete-question-${nextId++}`;

  private readonly injector = inject(Injector);
  private readonly deleteButton = viewChild<ElementRef<HTMLButtonElement>>('deleteButton');
  private readonly cancelButton = viewChild<ElementRef<HTMLButtonElement>>('cancelButton');

  protected readonly siteMonogram = computed(() => this.buildMonogram(this.product().siteKey));
  protected readonly siteLabel = computed(() => this.buildSiteLabel(this.product().siteKey));

  protected readonly lastCheckedLabel = computed(() => {
    const iso = this.product().lastCheckedAt;
    if (!iso) {
      return 'Sin revisar todavía';
    }
    const hours = Math.round((Date.now() - new Date(iso).getTime()) / 3_600_000);
    if (hours < 1) {
      return 'hace menos de 1 h';
    }
    if (hours < 24) {
      return `hace ${hours} h`;
    }
    return `hace ${Math.round(hours / 24)} d`;
  });

  protected askToDelete(): void {
    this.confirmingDelete.set(true);
    this.focusAfterRender(this.cancelButton);
  }

  protected cancelDelete(): void {
    this.confirmingDelete.set(false);
    this.focusAfterRender(this.deleteButton);
  }

  protected confirmDelete(): void {
    this.confirmingDelete.set(false);
    this.focusAfterRender(this.deleteButton);
    this.deleteRequested.emit();
  }

  protected formatPrice(value: number | null): string {
    return value == null ? '—' : '$' + new Intl.NumberFormat('es-CO').format(value);
  }

  private focusAfterRender(button: Signal<ElementRef<HTMLButtonElement> | undefined>): void {
    afterNextRender(() => button()?.nativeElement.focus(), { injector: this.injector });
  }

  private buildMonogram(siteKey: string): string {
    return siteKey
      .split('-')
      .map((part) => part.charAt(0))
      .join('')
      .slice(0, 2)
      .toUpperCase();
  }

  private buildSiteLabel(siteKey: string): string {
    return siteKey
      .split('-')
      .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
      .join(' ');
  }
}
