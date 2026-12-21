import { useState, useEffect } from 'react'
import type { Player } from '../types/Player'
import type { PageResponse } from '../types/PageResponse'
import { getPlayersPage } from '../api/playerApi'
import PlayerCard from '../components/PlayerCard'


function PlayersPage() {
    const [players, setPlayers] = useState<Player[]>([])
    const [searchNickname, setSearchNickname] = useState("")
    const [nationality, setNationality] = useState("")
    const [page, setPage] = useState(0)
    const [pageData, setPageData] = useState<PageResponse<Player> | null>(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")

    useEffect(() => {
        let ignore = false

        setLoading(true)
        setError("")

        getPlayersPage(page, 20, "all", searchNickname, nationality)
            .then(data => {
                if (!ignore) {
                    setPlayers(data.content)
                    setPageData(data)
                }
            })
            .catch(error => {
                if (!ignore) {
                    setError("Nie udało się pobrać zawodników")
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
    }, [page, searchNickname, nationality])


    return (
        <div className="players-page">
            <h1>Zawodnicy</h1>
            <input
                type="search"
                aria-label="Pseudonim zawodnika"
                placeholder="Szukaj zawodnika..."
                value={searchNickname}
                onChange={event => {
                    setSearchNickname(event.target.value)
                    setPage(0)
                }}
            />

            <input
                type="search"
                aria-label="Narodowość zawodnika"
                placeholder="Narodowość..."
                value={nationality}
                onChange={event => {
                    setNationality(event.target.value)
                    setPage(0)
                }}
            />

            {loading && <p>Ładowanie zawodników...</p>}

            {!loading && error && <p>{error}</p>}

            {!loading && !error && players.length === 0 && (
                <p>Nie znaleziono zawodników</p>
            )}

            {!loading && !error && players.map(player => (
                <PlayerCard
                    key={player.id}
                    id={player.id}
                    nickname={player.nickname}
                    firstName={player.firstName}
                    lastName={player.lastName}
                    nationality={player.nationality}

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

export default PlayersPage