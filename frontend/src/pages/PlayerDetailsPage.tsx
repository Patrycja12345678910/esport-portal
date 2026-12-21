import { useParams, Link } from 'react-router-dom'
import { useState, useEffect } from 'react'
import type { Player } from '../types/Player'
import { getPlayerById } from '../api/playerApi'
import PlayerCard from '../components/PlayerCard'

function PlayerDetailsPage() {
    const [player, setPlayer] = useState<Player | null>(null)
    const { id } = useParams()
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")

    useEffect(() => {
        let ignore = false

        setLoading(true)
        setError("")
        setPlayer(null)

        const playerId = Number(id)

        if (!Number.isSafeInteger(playerId) || playerId <= 0) {
            setError("Nieprawidłowy identyfikator zawodnika")
            setLoading(false)
            return
        }

        getPlayerById(playerId)
            .then(data => {
                if (!ignore) {
                    setPlayer(data)
                }
            })
            .catch(error => {
                if (!ignore) {
                    setError("Nie udało się pobrać zawodnika")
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
        <div className="players-page">
            <Link to="/players">← Powrót do zawodników</Link>
            <h1>Szczegóły zawodnika</h1>
            {loading && <p>Ładowanie szczegółów zawodnika...</p>}

            {!loading && error && <p>{error}</p>}
            {!loading && !error && player && (
                <PlayerCard
                    id={player.id}
                    showDetailsLink={false}
                    nickname={player.nickname}
                    firstName={player.firstName}
                    lastName={player.lastName}
                    nationality={player.nationality}

                />

            )}
        </div>
    )
}

export default PlayerDetailsPage