import type { Ranking } from '../types/Ranking'
import type { RankingHistory } from '../types/RankingHistory'


export async function getRankings(game: string): Promise<Ranking[]> {
    const params = new URLSearchParams()

    params.set("game", game)

    const response = await fetch(`/api/v1/rankings?${params.toString()}`)

    if (!response.ok) {
        throw new Error('Nie udało się pobrać statystyk')

    }
    const data = await response.json()

    return data
}

export async function getRankingHistory(game: string, teamId: number): Promise<RankingHistory[]> {
    const params = new URLSearchParams()

    params.set("game", game)
    params.set("teamId", String(teamId))

    const response = await fetch(`/api/v1/rankings/history?${params.toString()}`)

    if (!response.ok) {
        throw new Error('Nie udało się pobrać historii statystyk')

    }
    const data = await response.json()

    return data
}



