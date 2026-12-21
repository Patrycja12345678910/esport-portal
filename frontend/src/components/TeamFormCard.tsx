import type { TeamForm } from '../types/TeamForm'

interface TeamFormCardProps {
    form: TeamForm
}

function getStreakName(streakType: string | null): string {
    switch (streakType) {
        case "WIN":
            return "Zwycięstwa"
        case "LOSS":
            return "Porażki"
        default:
            return "Brak serii"
    }
}

function TeamFormCard(props: TeamFormCardProps) {
    return (
        <div className="team-form-card">
            <h3>Forma drużyny</h3>
            <p>Rozegrane mecze: {props.form.matchesPlayed}</p>
            <p>Zwycięstwa: {props.form.wins}</p>
            <p>Porażki: {props.form.losses}</p>
            <p>Procent zwycięstw: {props.form.winRate.toFixed(1)}%</p>
            <p>
                Aktualna seria: {getStreakName(props.form.streakType)}
                {" "}({props.form.streakLength})
            </p>

            <h4>Ostatnie wyniki</h4>

            <div className="recent-results">
                {props.form.recentResults.map((result, index) => (
                    <span
                        key={index}
                        className={`result-badge ${result === "W" ? "result-win" : "result-loss"}`}
                    >
            {result}
        </span>
                ))}
            </div>

        </div>
    )
}

export default TeamFormCard