export interface PasswordResetRequestDTO {
    email: string;
}

export interface PasswordResetResultDTO {
    success: boolean;
}

export interface PasswordFirstChangeDTO {
    token: string;
    nuovaPassword: string;
}

export interface PasswordResetConfirmDTO {
    token: string;
    nuovaPassword: string;
}
