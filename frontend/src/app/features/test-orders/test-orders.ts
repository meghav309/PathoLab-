import { Component, inject, Input } from "@angular/core";
import { CommonModule } from "@angular/common";
import {
  ReactiveFormsModule,
  FormBuilder,
  FormControl,
  Validators,
} from "@angular/forms";
import { MatButtonModule } from "@angular/material/button";
import { MatSnackBar } from "@angular/material/snack-bar";
import { MatProgressSpinnerModule } from "@angular/material/progress-spinner";
import { MatTabsModule } from "@angular/material/tabs";
import {
  MatDialog,
  MatDialogModule,
  MAT_DIALOG_DATA,
} from "@angular/material/dialog";
import { takeUntilDestroyed } from "@angular/core/rxjs-interop";
import { debounceTime, distinctUntilChanged, finalize, forkJoin } from "rxjs";
import { OrdersService } from "../../core/orders.service";
import { TestsService } from "../../core/tests.service";
import { ResultsService } from "../../core/results.service";
import { DashboardService } from "../../core/dashboard.service";
import { Order, LabTest, Result, Summary, localDate } from "../../core/models";
import { ReadState } from "../../core/request-state";
import { ConfirmDialog, StatusChip, EmptyState } from "../../shared/ui";
import { OrdersTable } from "../../shared/orders-table";
@Component({
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    EmptyState,
    OrdersTable,
  ],
  templateUrl: "./test-orders.html",
})
export class TestOrders {
  private fb = inject(FormBuilder).nonNullable;
  private snack = inject(MatSnackBar);
  saving = false;
  private orders = inject(OrdersService);
  private tests = inject(TestsService);
  state = new ReadState<Order[]>();
  catalog = new ReadState<LabTest[]>();
  filter = new FormControl("", { nonNullable: true });
  form = this.fb.group({
    patientName: [
      "",
      [
        Validators.required,
        Validators.pattern(/.*\S.*\S.*/),
        Validators.maxLength(255),
      ],
    ],
    phone: ["", [Validators.pattern(/^\d{10}$/), Validators.required]],
    testId: [0, Validators.min(1)],
    orderDate: [localDate(), Validators.required],
  });
  constructor() {
    this.refresh();
  }
  refresh() {
    this.state.load(this.orders.today());
    this.catalog.load(this.tests.list());
  }
  get filtered() {
    return (this.state.value() ?? []).filter(
      (o) => !this.filter.value || o.status === this.filter.value,
    );
  }
  save() {
    if (this.form.invalid || this.saving) return;
    this.saving = true;
    this.orders
      .create(this.form.getRawValue())
      .pipe(finalize(() => (this.saving = false)))
      .subscribe({
        next: (o) => {
          this.form.reset({ orderDate: localDate() });
          this.snack.open("Created " + o.orderNo, "Close", { duration: 5000 });
          this.refresh();
        },
        error: () => {},
      });
  }
}
