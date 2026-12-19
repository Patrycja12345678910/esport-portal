export interface Match {
    id: number
    tournamentName: string
    homeTeamName: string | null
    awayTeamName: string | null
    scheduledAt: string | null
    status: string
    homeScore: number | null
    awayScore: number | null
    gameSlug: string
    tournamentId: number

}