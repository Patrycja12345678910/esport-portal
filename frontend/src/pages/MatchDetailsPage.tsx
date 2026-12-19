import {useParams, Link } from 'react-router-dom'
import { useState, useEffect } from 'react';
import type {Match} from "../types/Match.ts";
import { getMatchById } from '../api/matchApi'
import MatchCard from '../components/MatchCard'

function MatchDetailsPage() {
    const [match, setMatch] = useState<Match | null>(null)
    const { id } = useParams()
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")

    useEffect(() => {
        let ignore = false

        setLoading(true)
        setError("")
        setMatch(null)

        const matchId = Number(id)

        if (!Number.isSafeInteger(matchId) || matchId <= 0) {
            setError("Nieprawidłowy identyfikator meczu")
            setLoading(false)
            return
        }

        getMatchById(matchId)
            .then(data => {
                if (!ignore) {
                    setMatch(data)
                }
            })
            .catch(error => {
                if (!ignore) {
                    setError("Nie udało się pobrać meczu")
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

    return (
        <div className="matches-page">
            <Link to="/matches">← Powrót do terminarza</Link>
            <h1>Szczegóły meczu</h1>
            {loading && <p>Ładowanie szczegółów meczu...</p>}

            {!loading && error && <p>{error}</p>}
            {!loading && !error && match && (
                <MatchCard
                    id={match.id}
                    showDetailsLink={false}
                    tournamentName={match.tournamentName}
                    gameSlug={match.gameSlug}
                    homeTeamName={match.homeTeamName}
                    awayTeamName={match.awayTeamName}
                    homeScore={match.homeScore}
                    awayScore={match.awayScore}
                    status={match.status}
                    scheduledAt={match.scheduledAt}
                    />

            )}
        </div>
    )
}

export default MatchDetailsPage