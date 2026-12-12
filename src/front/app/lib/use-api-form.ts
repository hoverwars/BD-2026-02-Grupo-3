import { useState } from "react";

import { ApiError, type ErrorCode } from "~/lib/api";

export type FormError = { code: ErrorCode; field: string | null };

/** Submission state of a form that sends its data to the API. */
export function useApiForm(send: (data: FormData) => Promise<void>) {
  const [pending, setPending] = useState(false);
  const [error, setError] = useState<FormError | null>(null);

  async function onSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    setError(null);
    setPending(true);
    try {
      await send(data);
    } catch (caught) {
      setError(
        caught instanceof ApiError
          ? { code: caught.code, field: caught.field }
          : { code: "UNKNOWN", field: null },
      );
    } finally {
      setPending(false);
    }
  }

  return { pending, error, onSubmit };
}
