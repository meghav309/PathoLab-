import { Component, Input } from "@angular/core";
import { Order } from "../core/models";
import { StatusChip, EmptyState } from "./ui";
@Component({
  selector: "orders-table",
  imports: [StatusChip, EmptyState],
  template: `@if (rows.length) {
      <div class="scroll">
        <table>
          <thead>
            <tr>
              <th>Order number</th>
              <th>Patient</th>
              <th>Test</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            @for (o of rows; track o.id) {
              <tr>
                <td class="identifier">{{ o.orderNo }}</td>
                <td>{{ o.patientName }}</td>
                <td>{{ o.test.name }}</td>
                <td><status-chip [value]="o.status" /></td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    } @else {
      <empty-state message="No orders match this view." />
    }`,
})
export class OrdersTable {
  @Input({ required: true }) rows: Order[] = [];
}
