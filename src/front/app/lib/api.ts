import es from "~/i18n/locales/es";

/** Codes that have a translation under `errors.<CODE>`. */
export type ErrorCode = keyof typeof es.errors;

export class ApiError extends Error {
  constructor(
    public code: ErrorCode,
    /** Name of the faulty input, if the error is tied to one. */
    public field: string | null,
    public status: number,
  ) {
    super(code);
  }
}

function toErrorCode(code: unknown): ErrorCode {
  return typeof code === "string" && Object.hasOwn(es.errors, code)
    ? (code as ErrorCode)
    : "UNKNOWN";
}

/** Calls the backend. Rejects with an ApiError when the request fails. */
export async function api<T>(
  path: string,
  { method = "GET", body }: { method?: "GET" | "POST" | "DELETE"; body?: unknown } = {},
): Promise<T> {
  let response: Response;
  try {
    response = await fetch(`/api${path}`, {
      method,
      headers: body ? { "Content-Type": "application/json" } : undefined,
      body: body ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new ApiError("NETWORK", null, 0);
  }

  if (!response.ok) {
    const error = await response.json().catch(() => null);
    throw new ApiError(
      toErrorCode(error?.code),
      error?.field ?? null,
      response.status,
    );
  }

  return (response.status === 204 ? undefined : await response.json()) as T;
}
