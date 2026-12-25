import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import axios from 'axios'
import type { SuggerimentoDTO } from '../../entities/riassortimento'
import { getSuggerimenti } from '../../services/riassortimentoService'

import '../../styles/riassortimento.css'

function numero(valore: number, decimali: number): string {
    return valore.toLocaleString('it-IT', {
        minimumFractionDigits: decimali,
        maximumFractionDigits: decimali,
    })
}

const RiassortimentoPage: React.FC = () => {
    const [righe, setRighe] = useState<SuggerimentoDTO[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState<string | null>(null)

    useEffect(() => {
        getSuggerimenti()
            .then(setRighe)
            .catch((e) => {
                console.error(e)
                setError(
                    axios.isAxiosError(e) && e.response?.status === 503
                        ? 'I suggerimenti non sono ancora stati calcolati.'
                        : 'Errore nel caricamento dei suggerimenti.',
                )
            })
            .finally(() => setLoading(false))
    }, [])

    return (
        <div className="riass-page">
            <main className="riass-inner">
                <header className="riass-header">
                    <div>
                        <h1 className="riass-title">Suggerimenti di riassortimento</h1>
                        {righe.length > 0 && (
                            <p className="riass-subtitle">Mese di riferimento: {righe[0].mese}</p>
                        )}
                    </div>
                    <Link to="/admin" className="riass-back">
                        ← Area gestionale
                    </Link>
                </header>

                {loading && <p>Caricamento…</p>}
                {error && <p role="alert">{error}</p>}

                {righe.length > 0 && (
                    <>
                        <div className="riass-table-wrapper">
                            <table className="riass-table">
                                <thead>
                                    <tr>
                                        <th scope="col">Posizione</th>
                                        <th scope="col">Modello</th>
                                        <th scope="col">Domanda mensile</th>
                                        <th scope="col">Stock</th>
                                        <th scope="col">Copertura (mesi)</th>
                                        <th scope="col">Punteggio</th>
                                        <th scope="col">Suggerimento</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {righe.map((r) => (
                                        <tr key={r.modello}>
                                            <td>{r.posizione}</td>
                                            <th scope="row">{r.modello}</th>
                                            <td>{numero(r.domanda, 1)}</td>
                                            <td>{r.stock}</td>
                                            <td>{numero(r.copertura, 1)}</td>
                                            <td>{numero(r.punteggio, 2)}</td>
                                            <td>{r.suggerimento}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                        <p className="riass-note">
                            Riassortire: copertura inferiore a 1,9 mesi. Monitorare: da 1,9 a 2,5 mesi.
                            Non acquistare: almeno 2,5 mesi. Il punteggio stabilisce l’ordine di priorità.
                        </p>
                    </>
                )}
            </main>
        </div>
    )
}

export default RiassortimentoPage
