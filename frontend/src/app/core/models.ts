export interface TestInput {
  name: string;
  code: string;
  sampleType: string;
  normalRange: string;
  price: number;
}
export interface LabTest extends TestInput {
  id: number;
  createdAt: string;
}
export type Status = "PENDING" | "COMPLETED";
export interface OrderInput {
  patientName: string;
  phone: string;
  testId: number;
  orderDate: string;
}
export interface Order extends Omit<OrderInput, "testId"> {
  id: number;
  orderNo: string;
  test: LabTest;
  status: Status;
  createdAt: string;
}
export interface ResultInput {
  resultValue: string;
  technicianNotes: string;
}
export interface Result extends ResultInput {
  id: number;
  order: Order;
  flag: "NORMAL" | "ABNORMAL" | "UNKNOWN";
  completedAt: string;
}
export interface Summary {
  today: number;
  pending: number;
  completed: number;
  totalTests: number;
}
export function localDate() {
  const d = new Date();
  return [
    d.getFullYear(),
    String(d.getMonth() + 1).padStart(2, "0"),
    String(d.getDate()).padStart(2, "0"),
  ].join("-");
}
