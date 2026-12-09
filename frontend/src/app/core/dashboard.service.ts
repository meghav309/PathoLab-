import { Injectable, inject } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { environment } from "../../environments/environment";
import {
  LabTest,
  Order,
  TestInput,
  OrderInput,
  Result,
  ResultInput,
  Summary,
  Status,
} from "./models";
@Injectable({ providedIn: "root" })
export class DashboardService {
  private http = inject(HttpClient);
  private base = environment.apiUrl;
  summary() {
    return this.http.get<Summary>(this.base + "/dashboard/summary");
  }
}
