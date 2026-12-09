import { Component, inject } from "@angular/core";
import { Router, RouterModule } from "@angular/router";
import { DatePipe } from "@angular/common";
@Component({
  selector: "app-shell",
  imports: [RouterModule, DatePipe],
  templateUrl: "./shell.html",
})
export class ShellComponent {
  router = inject(Router);
  open = false;
  date = new Date();
  links = [
    { path: "/dashboard", label: "Dashboard", icon: "▦" },
    { path: "/test-master", label: "Test Master", icon: "⚗" },
    { path: "/test-orders", label: "Test Orders", icon: "▤" },
    { path: "/result-entry", label: "Result Entry", icon: "✎" },
  ];
  get title() {
    return (
      this.links.find((l) => this.router.url.split("?")[0] === l.path)?.label ??
      "Dashboard"
    );
  }
}
