import axios from 'axios'

/** Messaggio inviato dal backend (400 e 409), oppure quello generico della pagina. */
export function messaggioErrore(err: unknown, generico: string): string {
    if (axios.isAxiosError(err)) {
        const messaggio = err.response?.data?.message
        const stato = err.response?.status
        if ((stato === 400 || stato === 409) && typeof messaggio === 'string') {
            return messaggio
        }
    }
    return generico
}
