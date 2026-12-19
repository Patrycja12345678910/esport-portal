import { BrowserRouter, Routes, Route } from 'react-router-dom'
import Navbar from './components/Navbar';
import HomePage from './pages/HomePage';
import './App.css'
import MatchesPage from "./pages/MatchesPage.tsx";
import MatchDetailsPage from './pages/MatchDetailsPage'
import TournamentsPage from './pages/TournamentsPage'
import TournamentDetailsPage from './pages/TournamentDetailsPage'

function App() {
    return (
        <BrowserRouter>
            <Navbar />
            <Routes>
                <Route path="/" element={<HomePage />} />
                <Route path="/matches" element={<MatchesPage />} />
                <Route path="/matches/:id" element={<MatchDetailsPage />} />
                <Route path="/tournaments" element={<TournamentsPage />} />
                <Route path="/tournaments/:id" element={<TournamentDetailsPage />} />


            </Routes>
        </BrowserRouter>
    )
}

export default App