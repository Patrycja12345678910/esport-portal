import type { Ranking } from './Ranking'
import type { TeamForm } from './TeamForm'
import type { HeadToHeadMatch } from './HeadToHeadMatch'

export interface Compare {
    team1: Ranking
    team2: Ranking
    headToHeadMatches: number
    team1Wins: number
    team2Wins: number
    headToHeadHistory: HeadToHeadMatch[]
    draws: number
    team1HeadToHeadWinRate: number
    team2HeadToHeadWinRate: number
    team1Form: TeamForm
    team2Form: TeamForm
}