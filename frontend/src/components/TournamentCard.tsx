import { Link } from 'react-router-dom'

interface TournamentCardProps {
    id: number
    name: string
    gameSlug: string | null
    startDate: string | null
    endDate: string | null
    status: string | null
    showDetailsLink?: boolean
}

function TournamentCard (props: TournamentCardProps) {
    return  (
        <div className="tournament-card">
            <h3>{props.name}</h3>
            <p>{props.gameSlug ?? "Nieznana gra"}</p>
            <p>{props.startDate ?? "Termin nieustalony"}</p>
            <p>{props.endDate ?? "Termin nieustalony"}</p>
            <p>{props.status ?? "Nieznany status"}</p>

            {props.showDetailsLink !== false && (
                <Link to={`/tournaments/${props.id}`}>
                    Zobacz szczegóły
                </Link>
            )}
        </div>

    )
}
export default TournamentCard