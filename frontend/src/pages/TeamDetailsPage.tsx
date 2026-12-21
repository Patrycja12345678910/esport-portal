import { useParams, Link } from 'react-router-dom'
import { useState, useEffect } from 'react'
import type { Team } from '../types/Team'
import { getTeamById, getTeamForm, getTeamMatchHistory } from '../api/teamApi'
import TeamCard from '../components/TeamCard'
import type { TeamForm } from '../types/TeamForm'
import TeamFormCard from '../components/TeamFormCard'
import type { Player } from '../types/Player'
import { getPlayersPage } from '../api/playerApi'
import PlayerCard from '../components/PlayerCard'
import type { Match } from '../types/Match'
import MatchCard from '../components/MatchCard'

function TeamDetailsPage() {
    const [team, setTeam] = useState<Team | null>(null)
    const { id } = useParams()
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")
    const [teamForm, setTeamForm] = useState<TeamForm | null>(null)
    const [selectedGame, setSelectedGame] = useState("cs2")
    const [limit, setLimit] = useState(5)
    const [formLoading, setFormLoading] = useState(true)
    const [formError, setFormError] = useState("")
    const [players, setPlayers] = useState<Player[]>([])
    const [rosterLoading, setRosterLoading] = useState(true)
    const [rosterError, setRosterError] = useState("")
    const [matches, setMatches] = useState<Match[]>([])
    const [matchesLoading, setMatchesLoading] = useState(true)
    const [matchesError, setMatchesError] = useState("")

    useEffect(() => {
        let ignore = false

        setLoading(true)
        setError("")
        setTeam(null)

        const teamId = Number(id)

        if (!Number.isSafeInteger(teamId) || teamId <= 0) {
            setError("Nieprawidłowy identyfikator drużyny")
            setLoading(false)
            return
        }

        getTeamById(teamId)
            .then(data => {
                if (!ignore) {
                    setTeam(data)
                }
            })
            .catch(error => {
                if (!ignore) {
                    setError("Nie udało się pobrać drużyny")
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

        setFormLoading(true)
        setFormError("")
        setTeamForm(null)

        const teamId = Number(id)

        if (!Number.isSafeInteger(teamId) || teamId <= 0) {
            setFormError("Nieprawidłowy identyfikator drużyny")
            setFormLoading(false)
            return
        }

        getTeamForm(teamId, selectedGame, limit)
            .then(data => {
                if (!ignore) {
                    setTeamForm(data)
                }
            })
            .catch(error => {
                if (!ignore) {
                    setFormError("Nie udało się pobrać statystyk drużyny")
                    console.error(error)
                }
            })
            .finally(() => {
                if (!ignore) {
                    setFormLoading(false)
                }
            })

        return () => {
            ignore = true
        }
    }, [id, selectedGame, limit])

    useEffect(() => {
        let ignore = false

        setRosterLoading(true)
        setRosterError("")
        setPlayers([])

        if (!id || !Number.isSafeInteger(Number(id)) || Number(id) <= 0) {
            setRosterError("Nieprawidłowy identyfikator drużyny")
            setRosterLoading(false)
            return
        }

        getPlayersPage(0, 100, id, "", "")
            .then(data => {
                if (!ignore) {
                    setPlayers(data.content)
                }
            })
            .catch(error => {
                if (!ignore) {
                    setRosterError("Nie udało się pobrać składu drużyny")
                    console.error(error)
                }
            })
            .finally(() => {
                if (!ignore) {
                    setRosterLoading(false)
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

        const teamId = Number(id)

        if (!Number.isSafeInteger(teamId) || teamId <= 0) {
            setMatchesError("Nieprawidłowy identyfikator drużyny")
            setMatchesLoading(false)
            return
        }

        getTeamMatchHistory(teamId, selectedGame)
            .then(data => {
                if (!ignore) {
                    setMatches(data)
                }
            })
            .catch(error => {
                if (!ignore) {
                    setMatchesError("Nie udało się pobrać historii meczów drużyny")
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
    }, [id, selectedGame])

    return (
        <div className="teams-page">
            <Link to="/teams">← Powrót do drużyn</Link>
            <h1>Szczegóły drużyny</h1>
            {loading && <p>Ładowanie szczegółów drużyny...</p>}

            {!loading && error && <p>{error}</p>}
            {!loading && !error && team && (
                <TeamCard
                    id={team.id}
                    showDetailsLink={false}
                    name={team.name}
                    acronym={team.acronym}
                    country={team.country}
                    logoUrl={team.logoUrl}
                />

            )}

            {!loading && !error && team && (
                <section>
                    <h2>Statystyki drużyny</h2>

                    <select
                        aria-label="Wybierz grę"
                        value={selectedGame}
                        onChange={event => setSelectedGame(event.target.value)}
                    >
                        <option value="cs2">Counter-Strike 2</option>
                        <option value="lol">League of Legends</option>
                    </select>

                    <select
                        aria-label="Liczba analizowanych meczów"
                        value={limit}
                        onChange={event => setLimit(Number(event.target.value))}
                    >
                        <option value={5}>Ostatnie 5 meczów</option>
                        <option value={10}>Ostatnie 10 meczów</option>
                        <option value={20}>Ostatnie 20 meczów</option>
                    </select>

                    {formLoading && <p>Ładowanie statystyk...</p>}

                    {!formLoading && formError && <p>{formError}</p>}

                    {!formLoading && !formError && teamForm && (
                        <TeamFormCard form={teamForm} />
                    )}
                </section>
            )}

            {!loading && !error && team && (
                <section>
                    <h2>Aktualny skład drużyny</h2>

                    {!loading && !error && team && (
                        <section>
                            <h2>Ostatnie mecze drużyny</h2>

                            {matchesLoading && <p>Ładowanie meczów...</p>}

                            {!matchesLoading && matchesError && (
                                <p>{matchesError}</p>
                            )}

                            {!matchesLoading && !matchesError && matches.length === 0 && (
                                <p>Brak zakończonych meczów dla wybranej gry</p>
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
                        </section>
                    )}

                    {rosterLoading && <p>Ładowanie składu...</p>}

                    {!rosterLoading && rosterError && (
                        <p>{rosterError}</p>
                    )}

                    {!rosterLoading && !rosterError && players.length === 0 && (
                        <p>Brak informacji o aktualnym składzie drużyny</p>
                    )}

                    {!rosterLoading && !rosterError && players.map(player => (
                        <PlayerCard
                            key={player.id}
                            id={player.id}
                            nickname={player.nickname}
                            firstName={player.firstName}
                            lastName={player.lastName}
                            nationality={player.nationality}
                        />
                    ))}
                </section>
            )}
        </div>
    )
}

export default TeamDetailsPage