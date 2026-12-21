import { useState, useEffect } from 'react'
import type { Team } from '../types/Team'
import type { PageResponse } from '../types/PageResponse'
import { getTeamsPage } from '../api/teamApi'
import TeamCard from '../components/TeamCard'


function TeamsPage() {
    const [teams, setTeams] = useState<Team[]>([])
    const [selectedGame, setSelectedGame] = useState("all")
    const [searchName, setSearchName] = useState("")
    const [page, setPage] = useState(0)
    const [pageData, setPageData] = useState<PageResponse<Team> | null>(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")

    useEffect(() => {
        let ignore = false

        setLoading(true)
        setError("")

        getTeamsPage(page, 20, selectedGame, searchName)
            .then(data => {
                if (!ignore) {
                    setTeams(data.content)
                    setPageData(data)
                }
            })
            .catch(error => {
                if (!ignore) {
                    setError("Nie udało się pobrać drużyn")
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
    }, [page, selectedGame, searchName])


    return (
        <div className="teams-page">
            <h1>Drużyny</h1>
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
            <input
                type="search"
                aria-label="Nazwa drużyny"
                placeholder="Szukaj drużyny..."
                value={searchName}
                onChange={event => {
                    setSearchName(event.target.value)
                    setPage(0)
                }}
            />

            {loading && <p>Ładowanie drużyn...</p>}

            {!loading && error && <p>{error}</p>}

            {!loading && !error && teams.length === 0 && (
                <p>Nie znaleziono drużyn</p>
            )}

            {!loading && !error && teams.map(team => (
                <TeamCard
                    key={team.id}
                    id={team.id}
                    name={team.name}
                    acronym={team.acronym}
                    country={team.country}
                    logoUrl={team.logoUrl}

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

export default TeamsPage