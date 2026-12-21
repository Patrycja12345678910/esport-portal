import { Link } from 'react-router-dom'

interface TeamCardProps {
    id: number
    name: string
    acronym: string | null
    country: string | null
    logoUrl: string | null
    showDetailsLink?: boolean
}

function TeamCard(props: TeamCardProps) {
    return (
        <div className="team-card">
            {props.logoUrl && (
                <img
                    src={props.logoUrl}
                    alt={`Logo ${props.name}`}
                    className="team-logo"
                />
            )}
            <h3>{props.name}</h3>
            <p>Skrót: {props.acronym ?? "Nieznany"}</p>
            <p>Kraj: {props.country ?? "Nieznany"}</p>

            {props.showDetailsLink !== false && (
                <Link to={`/teams/${props.id}`}>
                    Zobacz szczegóły
                </Link>
            )}

        </div>
    )
}
export default TeamCard









