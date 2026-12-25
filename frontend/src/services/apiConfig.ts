/** Indirizzo del backend: si cambia con la variabile VITE_API_URL al momento della build. */
export const API_URL: string = import.meta.env.VITE_API_URL ?? 'http://localhost:8080'
