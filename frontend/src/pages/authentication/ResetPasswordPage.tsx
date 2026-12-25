import { useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { confirmPasswordReset } from '../../services/passwordService';

import '../../styles/password.css';

const ResetPasswordPage: React.FC = () => {
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();
    const token = searchParams.get('token') ?? '';

    const [newPassword, setNewPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null>(null);

    async function handleSubmit(e: React.FormEvent<HTMLFormElement>) {
        e.preventDefault();
        setError(null);
        setSuccess(null);

        if (newPassword.length < 15) {
            setError('La password deve contenere almeno 15 caratteri.');
            return;
        }
        if (newPassword !== confirmPassword) {
            setError('Le password non coincidono.');
            return;
        }

        setLoading(true);
        try {
            const ok = await confirmPasswordReset({ token, nuovaPassword: newPassword });
            if (!ok) {
                setError(
                    'Il link non è valido o è scaduto. Richiedi un nuovo recupero password.',
                );
                return;
            }

            setSuccess(
                'Password aggiornata con successo. Verrai reindirizzato alla schermata di login.',
            );

            setTimeout(() => navigate('/login', { replace: true }), 1500);
        } catch (err) {
            console.error(err);
            setError('Errore durante il cambio password.');
        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="pw-page">
            <main className="pw-card">
                <h1 className="pw-title">Imposta una nuova password</h1>
                <p className="pw-subtitle">
                    Scegli la nuova password del tuo account AutoFlow.
                </p>

                {error && (
                    <div
                        className="pw-alert pw-alert--error"
                        data-test="reset-error"
                    >
                        {error}
                    </div>
                )}
                {success && (
                    <div
                        className="pw-alert pw-alert--success"
                        data-test="reset-success"
                    >
                        {success}
                    </div>
                )}

                <form
                    className="pw-form"
                    onSubmit={handleSubmit}
                    data-test="reset-form"
                >
                    <div className="pw-group">
                        <label className="pw-label" htmlFor="newPassword">
                            Nuova password
                        </label>
                        <input
                            id="newPassword"
                            type="password"
                            className="pw-input"
                            value={newPassword}
                            onChange={(e) => setNewPassword(e.target.value)}
                            required
                            data-test="reset-new"
                        />
                    </div>

                    <div className="pw-group">
                        <label className="pw-label" htmlFor="confirmPassword">
                            Conferma nuova password
                        </label>
                        <input
                            id="confirmPassword"
                            type="password"
                            className="pw-input"
                            value={confirmPassword}
                            onChange={(e) =>
                                setConfirmPassword(e.target.value)
                            }
                            required
                            data-test="reset-confirm"
                        />
                    </div>

                    <button
                        type="submit"
                        className="pw-btn"
                        disabled={loading}
                        data-test="reset-submit"
                    >
                        {loading ? 'Salvataggio...' : 'Cambia password'}
                    </button>
                </form>
            </main>
        </div>
    );
};

export default ResetPasswordPage;
