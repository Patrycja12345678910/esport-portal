import { useState, useEffect } from 'react'
import type { Tournament } from '../types/Tournament'
import type { PageResponse } from '../types/PageResponse'
import { getTournamentsPage } from '../api/tournamentApi'
import TournamentCard from '../components/TournamentCard'


function TournamentsPage() {
    const [tournaments, setTournaments] = useState<Tournament[]>([])
    const [selectedGame, setSelectedGame] = useState("all")
    const [page, setPage] = useState(0)
    const [pageData, setPageData] = useState<PageResponse<Tournament> | null>(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")

    useEffect(() => {
        let ignore = false

        setLoading(true)
        setError("")

        getTournamentsPage(page, 20, selectedGame)
            .then(data => {
                if (!ignore) {
                    setTournaments(data.content)
                    setPageData(data)
                }
            })
            .catch(error => {
                if (!ignore) {
                    setError("Nie udało się pobrać turniejów")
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
    }, [page, selectedGame])


    return (
        <div className="tournaments-page">
            <h1>Turnieje</h1>
            <select
                value={selectedGame}
                onChange={event => {
                    setSelectedGame(event.target.value)
                    setPage(0)
                }}
                >
                <option value="all">Wszystkie gry</option>
                <option value="cs2">Counter-Strike 2</option>
                <option value="lol">League of Legends</option>
            </select>
            {loading && <p>Ładowanie turniejów...</p>}

            {!loading && error && <p>{error}</p>}

            {!loading && !error && tournaments.length === 0 && (
                <p>Nie znaleziono turniejów</p>
            )}

            {!loading && !error && tournaments.map(tournament => (
                <TournamentCard
                    key={tournament.id}
                    id={tournament.id}
                    name={tournament.name}
                    gameSlug={tournament.gameSlug}
                    startDate={tournament.startDate}
                    endDate={tournament.endDate}
                    status={tournament.status}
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

export default TournamentsPage