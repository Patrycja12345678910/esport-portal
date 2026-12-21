import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import type { Ranking } from '../types/Ranking'
import { getRankings, getRankingHistory } from '../api/rankingApi'
import type { RankingHistory } from '../types/RankingHistory'
import RankingHistoryChart from '../components/RankingHistoryChart'

function RankingsPage() {
    const [rankings, setRankings] = useState<Ranking[]>([])
    const [selectedGame, setSelectedGame] = useState("cs2")
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")
    const [selectedTeamId, setSelectedTeamId] = useState("")
    const [history, setHistory] = useState<RankingHistory[]>([])
    const [historyLoading, setHistoryLoading] = useState(false)
    const [historyError, setHistoryError] = useState("")

    useEffect(() => {
        let ignore = false

        setLoading(true)
        setError("")
        setRankings([])

        getRankings(selectedGame)
            .then(data => {
                if (!ignore) {
                    setRankings(data)
                }
            })
            .catch(error => {
                if (!ignore) {
                    setError("Nie udało się pobrać rankingu")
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
    }, [selectedGame])

    useEffect(() => {
        let ignore = false

        setHistory([])
        setHistoryError("")
        setHistoryLoading(false)

        if (selectedTeamId === "") {
            return
        }

        setHistoryLoading(true)

        getRankingHistory(selectedGame, Number(selectedTeamId))
            .then(data => {
                if (!ignore) {
                    setHistory(data)
                }
            })
            .catch(error => {
                if (!ignore) {
                    setHistoryError("Nie udało się pobrać historii rankingu")
                    console.error(error)
                }
            })
            .finally(() => {
                if (!ignore) {
                    setHistoryLoading(false)
                }
            })

        return () => {
            ignore = true
        }
    }, [selectedGame, selectedTeamId])

    return (
        <div className="rankings-page">
            <h1>Ranking drużyn ELO</h1>

            <select
                aria-label="Wybierz grę"
                value={selectedGame}
                onChange={event => {
                    setSelectedGame(event.target.value)
                    setSelectedTeamId("")
                }}
            >
                <option value="cs2">Counter-Strike 2</option>
                <option value="lol">League of Legends</option>
            </select>

            {loading && <p>Ładowanie rankingu...</p>}

            {!loading && error && <p>{error}</p>}

            {!loading && !error && rankings.length === 0 && (
                <p>Brak danych rankingowych</p>
            )}

            {!loading && !error && rankings.length > 0 && (
                <table className="ranking-table">
                    <thead>
                    <tr>
                        <th>Pozycja</th>
                        <th>Drużyna</th>
                        <th>Mecze</th>
                        <th>Zwycięstwa</th>
                        <th>Porażki</th>
                        <th>Procent zwycięstw</th>
                        <th>ELO</th>
                    </tr>
                    </thead>

                    <tbody>
                    {rankings.map(ranking => (
                        <tr key={ranking.teamId}>
                            <td>{ranking.position}</td>

                            <td>
                                <Link to={`/teams/${ranking.teamId}`}>
                                    {ranking.teamName}
                                </Link>
                            </td>

                            <td>{ranking.matchesPlayed}</td>
                            <td>{ranking.wins}</td>
                            <td>{ranking.losses}</td>
                            <td>{ranking.winRate}</td>
                            <td>{ranking.rating.toFixed(0)}</td>

                        </tr>
                    ))}

                    </tbody>
                </table>
            )}

            {!loading && !error && rankings.length > 0 && (
                <section className="ranking-history">
                    <h2>Historia ratingu ELO</h2>

                    <select
                        aria-label="Wybierz drużynę"
                        value={selectedTeamId}
                        onChange={event => setSelectedTeamId(event.target.value)}
                    >
                        <option value="">Wybierz drużynę</option>

                        {rankings.map(ranking => (
                            <option key={ranking.teamId} value={ranking.teamId}>
                                {ranking.teamName}
                            </option>
                        ))}
                    </select>

                    {historyLoading && <p>Ładowanie historii rankingu...</p>}

                    {!historyLoading && historyError && (
                        <p>{historyError}</p>
                    )}

                    {!historyLoading && !historyError &&
                        selectedTeamId !== "" && history.length === 0 && (
                            <p>Brak historii ratingu dla tej drużyny</p>
                        )}

                    {!historyLoading && !historyError &&
                        selectedTeamId !== "" && history.length > 0 && (
                            <RankingHistoryChart history={history} />
                        )}
                </section>
            )}
        </div>
    )
}
export default RankingsPage