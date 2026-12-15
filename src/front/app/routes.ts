import { type RouteConfig, index, route } from "@react-router/dev/routes";

export default [
  index("routes/landing.tsx"),
  route("register", "routes/register.tsx"),
  route("login", "routes/login.tsx"),
  route("home", "routes/home.tsx"),
  route("flights", "routes/flights.tsx"),
  route("my-flights", "routes/my-flights.tsx"),
  route("my-flights/:ticketId", "routes/my-flight.tsx"),
  route("checkout/:flightIds", "routes/checkout.tsx"),
  // Component gallery: only registered outside of production builds.
  ...(process.env.NODE_ENV !== "production"
    ? [route("dev/components", "routes/dev.components.tsx")]
    : []),
] satisfies RouteConfig;
