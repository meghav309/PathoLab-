import { inject } from "@angular/core";
import { HttpInterceptorFn } from "@angular/common/http";
import { MatSnackBar } from "@angular/material/snack-bar";
import { catchError, throwError } from "rxjs";
export const errorInterceptor: HttpInterceptorFn = (request, next) => {
  const snack = inject(MatSnackBar);
  return next(request).pipe(
    catchError((error) => {
      const fields = Object.entries(error.error?.fieldErrors ?? {}).map(
        ([name, msg]) => name + " " + msg,
      );
      snack.open(
        [
          error.error?.message ?? "Request failed. Check the API connection.",
          ...fields,
        ].join(" "),
        "Close",
        { duration: 6000 },
      );
      return throwError(() => error);
    }),
  );
};
