export default {
  common: {
    loading: "Cargando...",
    unknownError: "Error desconocido",
  },
  root: {
    errorTitle: "¡Ups!",
    errorGeneric: "Ocurrió un error inesperado.",
    notFoundTitle: "404",
    notFoundDetails: "No se pudo encontrar la página solicitada.",
    errorTitleStatus: "Error",
  },
  home: {
    metaTitle: "Vuelos - Hola mundo",
    metaDescription: "Aplicación de reservas de vuelos",
    title: "Hola mundo",
    description: "Respuesta de <code>GET /api/hello</code>",
    apiError: "No se pudo conectar con la API: {{error}}",
  },
} as const;
