import { redirect } from "react-router";

import { api, ApiError } from "~/lib/api";

export type Client = {
  id: number;
  email: string;
  firstNames: string;
  lastNames: string;
};

async function getCurrentClient(): Promise<Client | null> {
  try {
    return await api<Client>("/clients/me");
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) return null;
    throw error;
  }
}

/** Guard for pages that need a logged-in client. */
export async function requireClient(): Promise<Client> {
  const client = await getCurrentClient();
  if (!client) throw redirect("/login");
  return client;
}

/** Guard for public pages: a logged-in client goes straight to /home. */
export async function requireGuest(): Promise<null> {
  // Public pages stay reachable when the API is down.
  const client = await getCurrentClient().catch(() => null);
  if (client) throw redirect("/home");
  return null;
}
