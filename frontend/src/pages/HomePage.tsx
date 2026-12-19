import { useState, useEffect } from 'react';
import type { Match } from '../types/Match';
import { getMatchesByStatus } from '../api/matchApi'
import MatchCard from '../components/MatchCard';

function HomePage() {

    const [liveMatches, setLiveMatches] = useState<Match[]>([])
    const [upcomingMatches, setUpcomingMatches] = useState<Match[]>([])
    const [finishedMatches, setFinishedMatches] = useState<Match[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")

    useEffect(() => {
        let ignore = false
        let inProgress = false

        const loadMatches = async () => {
            if (inProgress || ignore) {
                return
            }

            inProgress = true

            try {
                const [live, upcoming, finished] = await Promise.all([
                    getMatchesByStatus("running"),
                    getMatchesByStatus("not_started"),
                    getMatchesByStatus("finished")
                ])

                if (!ignore) {
                    setLiveMatches(live)
                    setUpcomingMatches(upcoming)

                    const now = Date.now()
                    const last24Hours = now - 24 * 60 * 60 * 1000

                    setFinishedMatches(
                        finished.filter(match => {
                            if (!match.scheduledAt) {
                                return false
                            }

                            const matchDate = new Date(match.scheduledAt).getTime()

                            return matchDate >= last24Hours && matchDate <= now
                        })
                    )

                    setError("")
                }
            } catch (error) {
                if (!ignore) {
                    setError("Nie udało się pobrać meczów")
                    console.error(error)
                }
            } finally {
                inProgress = false

                if (!ignore) {
                    setLoading(false)
                }
            }
        }

        loadMatches()

        const intervalId = setInterval(loadMatches, 30000)

        return () => {
            ignore = true
            clearInterval(intervalId)
        }
    }, [])


    return (
        <div>

            <h1>Esport Portal</h1>
            {loading && <p>Ładowanie meczów...</p>}

            {!loading && error && <p>{error}</p>}
            <p>Świat esportu w jednym miejscu</p>

            {!loading && !error && (
                <div className="matches-grid">

                <section className="matches-section">
                    <h2>Mecze na żywo</h2>
                    {liveMatches.length === 0 && (
                        <p>Brak trwających meczów</p>
                    )}

                    {liveMatches.map(match => (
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
                </section>

                <section className="matches-section">
                    <h2>Nadchodzące mecze</h2>
                    {upcomingMatches.length === 0 && (
                        <p>Brak nadchodzących meczów</p>
                    )}

                    {upcomingMatches.map(match => (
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
                </section>

                <section className="matches-section">
                    <h2>Wyniki z ostatnich 24 godzin</h2>
                    {finishedMatches.length === 0 && (
                        <p>Brak ostatnich meczów</p>
                    )}

                    {finishedMatches.map(match => (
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
                </section>

            </div>
            )}
        </div>
    )
}

export default HomePage