import {Link} from "react-router-dom";

interface PlayerCardProps {
    id: number
    nickname: string
    firstName: string | null
    lastName: string | null
    nationality: string | null
    showDetailsLink?: boolean
}

function PlayerCard(props: PlayerCardProps) {
    return (
        <div className="player-card">
            <h3>{props.nickname}</h3>
            <p>Imię: {props.firstName ?? "Nieznane"}</p>
            <p>Nazwisko: {props.lastName ?? "Nieznane"}</p>
            <p>Narodowość: {props.nationality ?? "Nieznana"}</p>
            {props.showDetailsLink !== false && (
                <Link to={`/players/${props.id}`}>
                    Zobacz szczegóły
                </Link>
            )}

        </div>
    )
}
export default PlayerCard