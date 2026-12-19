import { useState, useEffect } from 'react';
import type { Match } from '../types/Match';
import type { PageResponse } from '../types/PageResponse';
import { getMatchesPage } from '../api/matchApi';
import MatchCard from '../components/MatchCard';
import type { Tournament } from '../types/Tournament';
import { getAllTournaments } from '../api/tournamentApi';

function MatchesPage() {

    const [matches, setMatches] = useState<Match[]>([])
    const [selectedGame, setSelectedGame] = useState("all")
    const [selectedTournament, setSelectedTournament] = useState("all")
    const [selectedDate, setSelectedDate] = useState("")
    const [page, setPage] = useState(0)
    const [pageData, setPageData] = useState<PageResponse<Match> | null>(null)
    const [tournaments, setTournaments] = useState<Tournament[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")

    useEffect(() => {
        let ignore = false

        setLoading(true)
        setError("")

        getMatchesPage(page, selectedGame, selectedTournament, selectedDate)
            .then(data => {
                if (!ignore) {
                    setMatches(data.content)
                    setPageData(data)
                }
            })
            .catch(error => {
                if (!ignore) {
                    setError("Nie udało się pobrać meczów")
                    console.error(error)
                }
            })
            .finally(() => {
                if (!ignore) {
                    setLoading(false)
                }
            })

        return () => {
            ignore = true
        }
    }, [page, selectedGame, selectedTournament, selectedDate])

    useEffect(() => {
        getAllTournaments()
            .then(data => setTournaments(data))
            .catch(error => console.error(error))
    }, [])

    const filteredTournaments = tournaments.filter(
        tournament => selectedGame === "all" ||
            tournament.gameSlug === selectedGame
    )


    return (
        <div className="matches-page">
            <h1>Terminarz meczów</h1>
            <div className="matches-filters">
            <select
                value={selectedGame}
                onChange={event => {
                    setSelectedGame(event.target.value)
                    setSelectedTournament("all")
                    setPage(0)
                }}
                >
                <option value="all">Wszystkie gry</option>
                <option value="cs2">Counter-Strike 2</option>
                <option value="lol">League of Legends</option>
            </select>

            <select
                value={selectedTournament}
                onChange={event => {
                    setSelectedTournament(event.target.value)
                    setPage(0)
                }}
                >
                <option value="all">Wszystkie turnieje</option>

                {filteredTournaments.map(tournament => (
                    <option key={tournament.id} value={tournament.id}>
                        {tournament.name}
                    </option>
                ))}
            </select>

            <input
            type="date"
            value={selectedDate}
            onChange={event => {
                setSelectedDate(event.target.value)
                setPage(0)
            }}
            />

            <button onClick={() => {
                setSelectedGame("all")
                setSelectedTournament("all")
                setSelectedDate("")
                setPage(0)
            }}>
                Wyczyść filtry
            </button>
            </div>

            {loading && <p>Ładowanie meczów...</p>}

            {!loading && error && <p>{error}</p>}

            {!loading && !error && matches.length === 0 && (
                <p>Nie znaleziono meczów</p>
            )}

            {!loading && !error && matches.map(match => (
                <MatchCard
                    key={match.id}
                    id={match.id}
                    tournamentName={match.tournamentName}
                    gameSlug={match.gameSlug}
                    homeTeamName={match.homeTeamName}
                    awayTeamName={match.awayTeamName}
                    homeScore={match.homeScore}
                    awayScore={match.awayScore}
                    status={match.status}
                    scheduledAt={match.scheduledAt}
                />
            ))}

            <div className="pagination">
                <button
                    disabled={loading || !!error || page === 0}
                    onClick={() => setPage(page - 1)}
                >
                    Poprzednia
                </button>

                <p>
                    Strona {pageData?.totalPages ? page + 1 : 0}
                    {" "}z {pageData?.totalPages ?? 0}
                </p>

                <button
                    disabled={loading || !!error || !pageData || pageData.last}
                    onClick={() => setPage(page + 1)}
                >
                    Następna
                </button>
            </div>

        </div>
    )
}

export default MatchesPage