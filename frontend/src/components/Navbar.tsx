import { NavLink } from 'react-router-dom'

function Navbar() {
    return (
        <header className="navbar">
            <span className="navbar-logo">EsportPortal</span>

            <nav className="navbar-links">
                <NavLink to="/">Strona główna</NavLink>
                <NavLink to="/matches">Terminarz</NavLink>
                <NavLink to="/tournaments">Turnieje</NavLink>
                <NavLink to="/teams">Drużyny</NavLink>
                <NavLink to="/players">Zawodnicy</NavLink>
                <NavLink to="/rankings">Rankingi</NavLink>
                <NavLink to="/compare">Porównywarka</NavLink>
                <NavLink to="/favorites">Moje ulubione</NavLink>
                <NavLink to="/login">Zaloguj się</NavLink>

            </nav>
        </header>
    )
}
export default Navbar