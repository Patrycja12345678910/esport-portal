export interface TeamForm {
    teamId: number
    matchesPlayed: number
    wins: number
    losses: number
    winRate: number
    recentResults: string[]
    streakType: string | null
    streakLength: number

}