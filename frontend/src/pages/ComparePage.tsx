import { useState, useEffect } from 'react'
import type { Ranking } from '../types/Ranking'
import type { Compare } from '../types/Compare'
import { getRankings } from '../api/rankingApi'
import { compareTeams } from '../api/compareApi'
import TeamFormCard from '../components/TeamFormCard'
import CompareChart from '../components/CompareChart'

function ComparePage() {
    const [rankings, setRankings] = useState<Ranking[]>([])
    const [selectedGame, setSelectedGame] = useState("cs2")
    const [selectedTeam1, setSelectedTeam1] = useState("")
    const [selectedTeam2, setSelectedTeam2] = useState("")
    const [comparison, setComparison] = useState<Compare | null>(null)
    const [rankingsLoading, setRankingsLoading] = useState(true)
    const [rankingsError, setRankingsError] = useState("")
    const [loading, setLoading] = useState(false)
    const [error, setError] = useState("")

    useEffect(() => {
        let ignore = false

        setRankingsLoading(true)
        setRankingsError("")
        setRankings([])

        getRankings(selectedGame)
            .then(data => {
                if (!ignore) {
                    setRankings(data)
                }
            })
            .catch(error => {
                if (!ignore) {
                    setRankingsError("Nie udało się pobrać listy drużyn")
                    console.error(error)
                }
            })
            .finally(() => {
                if (!ignore) {
                    setRankingsLoading(false)
                }
            })

        return () => {
            ignore = true
        }
    }, [selectedGame])

    async function handleCompare() {
        setError("")
        setComparison(null)

        if (selectedTeam1 === "" || selectedTeam2 === "") {
            setError("Wybierz dwie drużyny")
            return
        }

        if (selectedTeam1 === selectedTeam2) {
            setError("Wybierz dwie różne drużyny")
            return
        }

        setLoading(true)

        try {
            const data = await compareTeams(
                selectedGame,
                Number(selectedTeam1),
                Number(selectedTeam2)
            )

            setComparison(data)
        } catch (error) {
            setError("Nie udało się porównać drużyn")
            console.error(error)
        } finally {
            setLoading(false)
        }
    }
    return (
        <div className="compare-page">
            <h1>Porównywarka drużyn</h1>

            <div className="compare-filters">
                <select
                    aria-label="Wybierz grę"
                    value={selectedGame}
                    disabled={loading}
                    onChange={event => {
                        setSelectedGame(event.target.value)
                        setSelectedTeam1("")
                        setSelectedTeam2("")
                        setComparison(null)
                        setError("")
                    }}
                >
                    <option value="cs2">Counter-Strike 2</option>
                    <option value="lol">League of Legends</option>
                </select>

                <select
                    aria-label="Pierwsza drużyna"
                    value={selectedTeam1}
                    disabled={loading || rankingsLoading}
                    onChange={event => {
                        setSelectedTeam1(event.target.value)
                        setComparison(null)
                        setError("")
                    }}
                >
                    <option value="">Wybierz pierwszą drużynę</option>

                    {rankings.map(ranking => (
                        <option key={ranking.teamId} value={ranking.teamId}>
                            {ranking.teamName}
                        </option>
                    ))}
                </select>

                <select
                    aria-label="Druga drużyna"
                    value={selectedTeam2}
                    disabled={loading || rankingsLoading}
                    onChange={event => {
                        setSelectedTeam2(event.target.value)
                        setComparison(null)
                        setError("")
                    }}
                >
                    <option value="">Wybierz drugą drużynę</option>

                    {rankings.map(ranking => (
                        <option key={ranking.teamId} value={ranking.teamId}>
                            {ranking.teamName}
                        </option>
                    ))}
                </select>

                <button
                    onClick={handleCompare}
                    disabled={loading || rankingsLoading || !!rankingsError}
                >
                    Porównaj
                </button>
            </div>

            {rankingsLoading && <p>Ładowanie drużyn...</p>}

            {rankingsError && <p>{rankingsError}</p>}

            {loading && <p>Porównywanie drużyn...</p>}

            {error && <p>{error}</p>}

            {!loading && !error && comparison && (
                <section className="comparison-results">
                    <h2>Porównanie statystyk</h2>

                    <table className="ranking-table">
                        <thead>
                        <tr>
                            <th>Statystyka</th>
                            <th>{comparison.team1.teamName}</th>
                            <th>{comparison.team2.teamName}</th>
                        </tr>
                        </thead>

                        <tbody>
                        <tr>
                            <td>Pozycja w rankingu</td>
                            <td>{comparison.team1.position}</td>
                            <td>{comparison.team2.position}</td>
                        </tr>

                        <tr>
                            <td>Rating ELO</td>
                            <td>{comparison.team1.rating.toFixed(0)}</td>
                            <td>{comparison.team2.rating.toFixed(0)}</td>
                        </tr>

                        <tr>
                            <td>Rozegrane mecze</td>
                            <td>{comparison.team1.matchesPlayed}</td>
                            <td>{comparison.team2.matchesPlayed}</td>
                        </tr>

                        <tr>
                            <td>Zwycięstwa</td>
                            <td>{comparison.team1.wins.toFixed(0)}</td>
                            <td>{comparison.team2.wins.toFixed(0)}</td>
                        </tr>

                        <tr>
                            <td>Porażki</td>
                            <td>{comparison.team1.losses}</td>
                            <td>{comparison.team2.losses}</td>
                        </tr>

                        <tr>
                            <td>Procent zwycięstw</td>
                            <td>{comparison.team1.winRate.toFixed(1)}%</td>
                            <td>{comparison.team2.winRate.toFixed(1)}%</td>
                        </tr>
                        </tbody>
                    </table>
                    <CompareChart comparison={comparison} />
                    <h2>Forma ostatnich 5 meczów</h2>

                    <div className="compare-grid">
                        <div>
                            <h3>{comparison.team1.teamName}</h3>
                            <TeamFormCard form={comparison.team1Form} />
                        </div>

                        <div>
                            <h3>{comparison.team2.teamName}</h3>
                            <TeamFormCard form={comparison.team2Form} />
                        </div>
                    </div>

                    <h2>Bezpośrednie spotkania (H2H)</h2>

                    <p>Liczba spotkań: {comparison.headToHeadMatches}</p>

                    {comparison.headToHeadMatches === 0 ? (
                        <p>Brak zapisanych bezpośrednich spotkań</p>
                    ) : (
                        <div>
                            <p>
                                Zwycięstwa {comparison.team1.teamName}:
                                {" "}{comparison.team1Wins}
                            </p>

                            <p>
                                Zwycięstwa {comparison.team2.teamName}:
                                {" "}{comparison.team2Wins}
                            </p>

                            <p>Remisy: {comparison.draws}</p>

                            <p>
                                Procent zwycięstw {comparison.team1.teamName}:
                                {" "}{comparison.team1HeadToHeadWinRate.toFixed(1)}%
                            </p>

                            <p>
                                Procent zwycięstw {comparison.team2.teamName}:
                                {" "}{comparison.team2HeadToHeadWinRate.toFixed(1)}%
                            </p>
                        </div>
                    )}

                    {comparison.headToHeadHistory.length > 0 && (
                        <table className="ranking-table">
                            <thead>
                            <tr>
                                <th>Data</th>
                                <th>Drużyna 1</th>
                                <th>Wynik</th>
                                <th>Drużyna 2</th>
                            </tr>
                            </thead>

                            <tbody>
                            {comparison.headToHeadHistory.map(match => (
                                <tr key={match.matchId}>
                                    <td>
                                        {new Date(match.date).toLocaleDateString("pl-PL")}
                                    </td>
                                    <td>{match.homeTeamName}</td>
                                    <td>{match.homeScore} : {match.awayScore}</td>
                                    <td>{match.awayTeamName}</td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    )}
                </section>
            )}
        </div>
    )
}
export default ComparePage