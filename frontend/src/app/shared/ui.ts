import { Component, Input, inject } from "@angular/core";
import { MatDialogModule, MAT_DIALOG_DATA } from "@angular/material/dialog";
import { MatButtonModule } from "@angular/material/button";
@Component({
  selector: "status-chip",
  template: '<span class="chip" [attr.data-status]="value">{{value}}</span>',
})
export class StatusChip {
  @Input({ required: true }) value!: string;
}
@Component({
  selector: "empty-state",
  template: '<p class="empty">{{message}}</p>',
})
export class EmptyState {
  @Input({ required: true }) message!: string;
}
@Component({
  imports: [MatDialogModule, MatButtonModule],
  template: `<h2 mat-dialog-title>Complete this order?</h2>
    <mat-dialog-content
      >Save the result for {{ orderNo }}? The completed result is
      final.</mat-dialog-content
    >
    <mat-dialog-actions
      ><button mat-button [mat-dialog-close]="false">Cancel</button
      ><button mat-flat-button [mat-dialog-close]="true">
        Complete order
      </button></mat-dialog-actions
    >`,
})
export class ConfirmDialog {
  orderNo = inject<string>(MAT_DIALOG_DATA);
}
