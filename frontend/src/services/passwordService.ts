// src/services/passwordService.ts
import axios from 'axios';
import { API_URL } from './apiConfig';
import type {
    PasswordResetRequestDTO,
    PasswordResetResultDTO,
    PasswordResetConfirmDTO,
    PasswordFirstChangeDTO,
} from '../entities/password';
import { getAuthState } from './authService';

const API_BASE_URL = API_URL;

export async function forgotPassword(
    payload: PasswordResetRequestDTO,
): Promise<PasswordResetResultDTO> {
    const res = await axios.post<PasswordResetResultDTO>(
        `${API_BASE_URL}/auth/password/reset-request`,
        payload,
    );
    // Risposta identica per e-mail registrate e non, per non rivelare quali account esistono
    return res.data;
}

// Imposta la nuova password usando il token monouso ricevuto via e-mail
export async function confirmPasswordReset(
    payload: PasswordResetConfirmDTO,
): Promise<boolean> {
    const res = await axios.post<boolean>(
        `${API_BASE_URL}/auth/password/reset-confirm`,
        payload,
    );
    return res.data;
}

export async function changePasswordAfterReset(
    nuovaPassword: string,
): Promise<boolean> {
    const { token } = getAuthState();
    if (!token) {
        throw new Error('Token di sessione mancante');
    }

    // IMPORTANTE per TC3: il backend si aspetta "Bearer <token>"
    const payload: PasswordFirstChangeDTO = {
        token: `Bearer ${token}`,
        nuovaPassword,
    };

    const res = await axios.post<boolean>(
        `${API_BASE_URL}/auth/password/first-change`,
        payload,
    );
    // Il backend restituisce:
    //  - true  se token valido e primo accesso -> password aggiornata
    //  - false se token inesistente o cambio password non richiesto
    return res.data;
}
