import { Link } from 'react-router-dom'


interface MatchCardProps {
    id: number
    showDetailsLink?: boolean
    tournamentName: string
    gameSlug: string
    homeTeamName: string | null
    awayTeamName: string | null
    homeScore: number | null
    awayScore: number | null
    status: string
    scheduledAt: string | null
}

function getStatusName(status: string): string {
    switch (status) {
        case "running":
            return "Na żywo"
        case "not_started":
            return "Nadchodzący"
        case "finished":
            return "Zakończony"
        case "canceled":
            return "Anulowany"
        default:
            return status
    }
}

function getGameName(gameSlug: string): string {
    switch (gameSlug) {
        case "cs2":
            return "Counter-Strike 2"
        case "lol":
            return "League of Legends"
        default:
            return gameSlug
    }
}

function formatMatchDate(date: string | null): string {
    if (date === null) {
        return "Termin nieustalony"
    }

    return new Date(date).toLocaleString("pl-PL")
}


function MatchCard(props: MatchCardProps) {
    return (
        <div className="match-card">
            <h3>{props.tournamentName}</h3>
            <p>{getGameName(props.gameSlug)}</p>
            <p>{props.homeTeamName ?? "TBD"} - {props.awayTeamName ?? "TBD"}</p>
            <p>{props.homeScore ?? "-"} - {props.awayScore ?? "-"}</p>
            <p>{getStatusName(props.status)}</p>
            <p>{formatMatchDate(props.scheduledAt)}</p>
            {props.showDetailsLink !== false && (
                <Link to={`/matches/${props.id}`}>
                    Zobacz szczegóły
                </Link>
            )}

        </div>
    )
}

export default MatchCard