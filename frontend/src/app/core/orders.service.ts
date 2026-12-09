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
export class OrdersService {
  private http = inject(HttpClient);
  private base = environment.apiUrl;
  today() {
    return this.http.get<Order[]>(this.base + "/orders/today");
  }
  list(status: Status) {
    return this.http.get<Order[]>(this.base + "/orders", {
      params: { status },
    });
  }
  create(input: OrderInput) {
    return this.http.post<Order>(this.base + "/orders", input);
  }
}
