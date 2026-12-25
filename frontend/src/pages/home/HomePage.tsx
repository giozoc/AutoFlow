import { Link } from 'react-router-dom'

import '../../styles/home.css'

/** Presentazione della concessionaria. I dati sono fittizi, come quelli stampati sulla fattura simulata. */
const HomePage: React.FC = () => (
    <div className="home-page">
        <main className="home-inner">
            <h1 className="home-title">Concessionaria di prova</h1>
            <p className="home-text">
                Vendiamo auto nuove e usate. Nello showroom online puoi vedere i
                veicoli disponibili, scegliere gli optional e chiedere una
                proposta, che un nostro addetto prenderà in carico.
            </p>

            <div className="home-actions">
                <Link to="/showroom" className="home-btn">
                    Vai allo showroom
                </Link>
                <Link to="/login" className="home-link">
                    Accedi
                </Link>
                <Link to="/register" className="home-link">
                    Registrati
                </Link>
            </div>

            <h2 className="home-subtitle">Contatti</h2>
            <address className="home-contacts">
                Via Esempio 1, 84084 Fisciano (SA)
                <br />
                Telefono: 089 000000
                <br />
                E-mail: info@autoflow.example
            </address>
            <p className="home-note">Dati fittizi, a scopo dimostrativo.</p>
        </main>
    </div>
)

export default HomePage
