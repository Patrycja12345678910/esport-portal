import { useParams, Link } from 'react-router-dom'
import { useState, useEffect } from 'react'
import type { Tournament } from '../types/Tournament'
import { getTournamentById } from '../api/tournamentApi'
import TournamentCard from '../components/TournamentCard'
import type { Match } from '../types/Match'
import { getMatchesPage } from '../api/matchApi'
import MatchCard from '../components/MatchCard'
import type { PageResponse } from '../types/PageResponse'


function TournamentDetailsPage() {
    const [tournament, setTournament] = useState<Tournament | null>(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")
    const [matches, setMatches] = useState<Match[]>([])
    const [matchesLoading, setMatchesLoading] = useState(true)
    const [matchesError, setMatchesError] = useState("")
    const [page, setPage] = useState(0)
    const [pageData, setPageData] = useState<PageResponse<Match> | null>(null)
    const { id } = useParams()

    useEffect(() => {
        let ignore = false

        setLoading(true)
        setError("")
        setTournament(null)

        const tournamentId = Number(id)

        if (!Number.isSafeInteger(tournamentId) || tournamentId <= 0) {
            setError("Nieprawidłowy identyfikator turnieju")
            setLoading(false)
            return
        }

        getTournamentById(tournamentId)
            .then(data => {
                if (!ignore) {
                    setTournament(data)
                }
            })
            .catch(error => {
                if (!ignore) {
                    setError("Nie udało się pobrać turnieju")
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
    }, [id])

    useEffect(() => {
        let ignore = false

        setMatchesLoading(true)
        setMatchesError("")
        setMatches([])
        setPageData(null)

        if (!id || !Number.isSafeInteger(Number(id)) || Number(id) <= 0) {
            setMatchesError("Nieprawidłowy identyfikator turnieju")
            setMatchesLoading(false)
            return
        }

        getMatchesPage(page, "all", id, "")
            .then(data => {
                if (!ignore) {
                    setMatches(data.content)
                    setPageData(data)
                }
            })
            .catch(error => {
                if (!ignore) {
                    setMatchesError("Nie udało się pobrać meczów turnieju")
                    console.error(error)
                }
            })
            .finally(() => {
                if (!ignore) {
                    setMatchesLoading(false)
                }
            })

        return () => {
            ignore = true
        }
    }, [id, page])

    return (
        <div className="tournaments-page">
            <h1>Szczegóły turnieju</h1>
            <Link to="/tournaments">Wróć do turniejów</Link>
            {loading && <p>Ładowanie turnieju...</p>}

            {!loading && error && <p>{error}</p>}
            {!loading && !error && tournament && (
                <TournamentCard
                    id={tournament.id}
                    name={tournament.name}
                    gameSlug={tournament.gameSlug}
                    startDate={tournament.startDate}
                    endDate={tournament.endDate}
                    status={tournament.status}
                    showDetailsLink={false}

                />
            )}

            {!loading && !error && tournament && (
                <section>
                    <h2>Mecze turnieju</h2>

                    {matchesLoading && <p>Ładowanie meczów...</p>}

                    {!matchesLoading && matchesError && (
                        <p>{matchesError}</p>
                    )}

                    {!matchesLoading && !matchesError && matches.length === 0 && (
                        <p>Brak meczów dla tego turnieju</p>
                    )}

                    {!matchesLoading && !matchesError && matches.map(match => (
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
                            disabled={matchesLoading || !!matchesError || page === 0}
                            onClick={() => setPage(page - 1)}
                        >
                            Poprzednia
                        </button>

                        <p>
                            Strona {pageData?.totalPages ? page + 1 : 0}
                            {" "}z {pageData?.totalPages ?? 0}
                        </p>

                        <button
                            disabled={matchesLoading || !!matchesError || !pageData || pageData.last}
                            onClick={() => setPage(page + 1)}
                        >
                            Następna
                        </button>
                    </div>

                </section>
                )}
        </div>
    )
}

export default TournamentDetailsPage

