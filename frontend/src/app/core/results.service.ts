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
export class ResultsService {
  private http = inject(HttpClient);
  private base = environment.apiUrl;
  list() {
    return this.http.get<Result[]>(this.base + "/results");
  }
  complete(id: number, input: ResultInput) {
    return this.http.post<Result>(
      this.base + "/orders/" + id + "/result",
      input,
    );
  }
  pdf(id: number) {
    return this.http.get(this.base + "/orders/" + id + "/report.pdf", {
      responseType: "blob",
    });
  }
}
