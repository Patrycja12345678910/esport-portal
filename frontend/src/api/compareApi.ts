import type { Compare } from '../types/Compare'

export async function compareTeams(game: string, team1Id: number, team2Id: number): Promise<Compare> {
    const params = new URLSearchParams()

    params.set("game", game)
    params.set("team1Id", String(team1Id))
    params.set("team2Id", String(team2Id))


    const response = await fetch(`/api/v1/compare?${params.toString()}`)

    if (!response.ok) {
        throw new Error('Nie udało się pobrać porównania')
    }
    const data = await response.json()

    return data

}



