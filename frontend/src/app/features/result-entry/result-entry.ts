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
    ReactiveFormsModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    MatTabsModule,
    StatusChip,
    EmptyState,
  ],
  templateUrl: "./result-entry.html",
})
export class ResultEntry {
  private fb = inject(FormBuilder).nonNullable;
  private snack = inject(MatSnackBar);
  saving = false;
  private orders = inject(OrdersService);
  private results = inject(ResultsService);
  private dialogs = inject(MatDialog);
  pending = new ReadState<Order[]>();
  completed = new ReadState<Result[]>();
  search = new FormControl("", { nonNullable: true });
  selected: Order | null = null;
  form = this.fb.group({
    resultValue: [
      "",
      [
        Validators.required,
        Validators.pattern(/\S/),
        Validators.maxLength(255),
      ],
    ],
    technicianNotes: ["", Validators.maxLength(2000)],
  });
  constructor() {
    this.refresh();
  }
  refresh() {
    this.pending.load(this.orders.list("PENDING"));
    this.completed.load(this.results.list());
  }
  get filtered() {
    const term = this.search.value.trim().toLowerCase();
    return (this.pending.value() ?? []).filter((o) =>
      (o.orderNo + " " + o.patientName + " " + o.test.name)
        .toLowerCase()
        .includes(term),
    );
  }
  choose(o: Order) {
    this.selected = o;
    this.form.reset();
  }
  view(r: Result) {
    this.dialogs.open(ResultDialog, {
      data: r,
      width: "540px",
      maxHeight: "90vh",
    });
  }
  save() {
    const o = this.selected;
    if (!o || this.saving || this.form.invalid) return;
    this.saving = true;
    this.dialogs
      .open(ConfirmDialog, { data: o.orderNo })
      .afterClosed()
      .subscribe((ok) => {
        if (!ok) {
          this.saving = false;
          return;
        }
        this.results
          .complete(o.id, this.form.getRawValue())
          .pipe(finalize(() => (this.saving = false)))
          .subscribe({
            next: () => {
              this.selected = null;
              this.form.reset();
              this.snack.open("Result saved for " + o.orderNo, "Close", {
                duration: 4000,
              });
              this.refresh();
            },
            error: (e) => {
              if (e.status === 409) {
                this.selected = null;
                this.refresh();
              }
            },
          });
      });
  }
}
@Component({
  imports: [CommonModule, MatDialogModule, MatButtonModule, StatusChip],
  template: `<h2 mat-dialog-title>Test report</h2>
    <mat-dialog-content
      ><dl>
        <dt>Order number</dt>
        <dd>{{ o.orderNo }}</dd>
        <dt>Patient</dt>
        <dd>{{ o.patientName }}</dd>
        <dt>Phone</dt>
        <dd>{{ o.phone }}</dd>
        <dt>Order date</dt>
        <dd>{{ o.orderDate }}</dd>
        <dt>Test</dt>
        <dd>{{ o.test.name }} · {{ o.test.code }}</dd>
        <dt>Sample type</dt>
        <dd>{{ o.test.sampleType }}</dd>
        <dt>Normal range</dt>
        <dd>{{ o.test.normalRange }}</dd>
      </dl>
      <dl>
        <dt>Result value</dt>
        <dd>{{ r.resultValue }}</dd>
        <dt>Flag</dt>
        <dd><status-chip [value]="r.flag" /></dd>
        <dt>Technician notes</dt>
        <dd>{{ r.technicianNotes || "—" }}</dd>
        <dt>Completed</dt>
        <dd>{{ r.completedAt | date: "medium" }}</dd>
      </dl></mat-dialog-content
    ><mat-dialog-actions
      ><button mat-button mat-dialog-close>Close</button
      ><button mat-flat-button (click)="download()" [disabled]="busy">
        {{ busy ? "Downloading…" : "Download PDF" }}
      </button></mat-dialog-actions
    >`,
})
export class ResultDialog {
  r = inject<Result>(MAT_DIALOG_DATA);
  o = this.r.order;
  busy = false;
  private results = inject(ResultsService);
  download() {
    this.busy = true;
    this.results
      .pdf(this.o.id)
      .pipe(finalize(() => (this.busy = false)))
      .subscribe({
        next: (file) => {
          const url = URL.createObjectURL(file);
          const link = document.createElement("a");
          link.href = url;
          link.download = this.o.orderNo + ".pdf";
          link.click();
          setTimeout(() => URL.revokeObjectURL(url), 1000);
        },
        error: () => {},
      });
  }
}
