import { BrowserRouter, Routes, Route } from 'react-router-dom'
import Navbar from './components/Navbar';
import HomePage from './pages/HomePage';
import './App.css'
import MatchesPage from "./pages/MatchesPage.tsx";
import MatchDetailsPage from './pages/MatchDetailsPage'
import TournamentsPage from './pages/TournamentsPage'
import TournamentDetailsPage from './pages/TournamentDetailsPage'
import TeamsPage from './pages/TeamsPage'
import TeamDetailsPage from './pages/TeamDetailsPage'
import PlayersPage from './pages/PlayersPage'
import PlayerDetailsPage from './pages/PlayerDetailsPage'
import RankingsPage from './pages/RankingsPage'
import ComparePage from './pages/ComparePage'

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
                <Route path="/teams" element={<TeamsPage />} />
                <Route path="/teams/:id" element={<TeamDetailsPage />} />
                <Route path="/players" element={<PlayersPage />} />
                <Route path="/players/:id" element={<PlayerDetailsPage />} />
                <Route path="/rankings" element={<RankingsPage />} />
                <Route path="/compare" element={<ComparePage />} />


            </Routes>
        </BrowserRouter>
    )
}

export default App