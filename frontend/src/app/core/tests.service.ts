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
export class TestsService {
  private http = inject(HttpClient);
  private base = environment.apiUrl;
  list(name = "") {
    return this.http.get<LabTest[]>(this.base + "/tests", { params: { name } });
  }
  create(input: TestInput) {
    return this.http.post<LabTest>(this.base + "/tests", input);
  }
}
