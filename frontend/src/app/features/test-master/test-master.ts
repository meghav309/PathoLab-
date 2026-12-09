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
  ],
  templateUrl: "./test-master.html",
})
export class TestMaster {
  private fb = inject(FormBuilder).nonNullable;
  private snack = inject(MatSnackBar);
  saving = false;
  private tests = inject(TestsService);
  state = new ReadState<LabTest[]>();
  search = new FormControl("", { nonNullable: true });
  form = this.fb.group({
    name: [
      "",
      [
        Validators.required,
        Validators.pattern(/\S/),
        Validators.maxLength(255),
      ],
    ],
    code: [
      "",
      [
        Validators.required,
        Validators.pattern(/\S/),
        Validators.maxLength(255),
      ],
    ],
    sampleType: [
      "",
      [
        Validators.required,
        Validators.pattern(/\S/),
        Validators.maxLength(255),
      ],
    ],
    normalRange: [
      "",
      [
        Validators.required,
        Validators.pattern(/\S/),
        Validators.maxLength(255),
      ],
    ],
    price: [
      0,
      [
        Validators.required,
        Validators.min(0.01),
        Validators.pattern(/^\d{1,10}(\.\d{1,2})?$/),
      ],
    ],
  });
  constructor() {
    this.refresh();
    this.search.valueChanges
      .pipe(debounceTime(300), distinctUntilChanged(), takeUntilDestroyed())
      .subscribe(() => this.refresh());
  }
  refresh() {
    this.state.load(this.tests.list(this.search.value));
  }
  save() {
    if (this.form.invalid || this.saving) return;
    this.saving = true;
    this.tests
      .create(this.form.getRawValue())
      .pipe(finalize(() => (this.saving = false)))
      .subscribe({
        next: (test) => {
          this.form.reset();
          this.snack.open(test.name + " added", "Close", { duration: 3500 });
          this.refresh();
        },
        error: () => {},
      });
  }
}
