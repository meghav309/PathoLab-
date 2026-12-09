import { Routes } from "@angular/router";
export const routes: Routes = [
  {
    path: "dashboard",
    title: "Dashboard · PathoLab",
    loadComponent: () =>
      import("./features/dashboard/dashboard").then((m) => m.Dashboard),
  },
  {
    path: "test-master",
    title: "Test Master · PathoLab",
    loadComponent: () =>
      import("./features/test-master/test-master").then((m) => m.TestMaster),
  },
  {
    path: "test-orders",
    title: "Test Orders · PathoLab",
    loadComponent: () =>
      import("./features/test-orders/test-orders").then((m) => m.TestOrders),
  },
  {
    path: "result-entry",
    title: "Result Entry · PathoLab",
    loadComponent: () =>
      import("./features/result-entry/result-entry").then((m) => m.ResultEntry),
  },
  { path: "**", redirectTo: "dashboard" },
];
