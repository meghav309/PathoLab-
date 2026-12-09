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
  imports: [OrdersTable, MatProgressSpinnerModule, MatButtonModule],
  templateUrl: "./dashboard.html",
})
export class Dashboard {
  private dashboard = inject(DashboardService);
  private orders = inject(OrdersService);
  state = new ReadState<{ summary: Summary; orders: Order[] }>();
  cards = [
    { key: "today", label: "Today's orders", icon: "▤" },
    { key: "pending", label: "Pending", icon: "◷" },
    { key: "completed", label: "Completed", icon: "✓" },
    { key: "totalTests", label: "Total tests", icon: "⚗" },
  ] as const;
  constructor() {
    this.refresh();
  }
  refresh() {
    this.state.load(
      forkJoin({
        summary: this.dashboard.summary(),
        orders: this.orders.today(),
      }),
    );
  }
}
