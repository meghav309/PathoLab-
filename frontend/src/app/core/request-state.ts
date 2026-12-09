import { DestroyRef, inject, signal } from "@angular/core";
import { Observable, Subscription, finalize } from "rxjs";
import { takeUntilDestroyed } from "@angular/core/rxjs-interop";
/** Replace an outstanding read when the search changes or the user refreshes. */
export class ReadState<T> {
  readonly value = signal<T | null>(null);
  readonly loading = signal(false);
  readonly failed = signal(false);
  private current?: Subscription;
  private destroy = inject(DestroyRef);
  load(source: Observable<T>) {
    this.current?.unsubscribe();
    this.loading.set(true);
    this.failed.set(false);
    this.current = source
      .pipe(
        takeUntilDestroyed(this.destroy),
        finalize(() => this.loading.set(false)),
      )
      .subscribe({
        next: (data) => this.value.set(data),
        error: () => {
          this.value.set(null);
          this.failed.set(true);
        },
      });
  }
}
