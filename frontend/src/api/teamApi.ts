import type { Team } from '../types/Team'
import type { PageResponse } from '../types/PageResponse'
import type { TeamForm } from '../types/TeamForm'
import type { Match } from '../types/Match'

export async function getTeamsPage(page: number, size: number, game: string, name: string): Promise<PageResponse<Team>> {
    const params = new URLSearchParams()

    params.set("page", String(page))
    params.set("size", String(size))

    if (game !== "all") {
        params.set("game", game)
    }

    if (name.trim() !== "") {
        params.set("name", name.trim())
    }
    const response = await fetch(`/api/v1/teams?${params.toString()}`)

    if (!response.ok) {
        throw new Error('Nie udało się pobrać drużyn')

    }
    const data = await response.json()

    return data
}

export async function getTeamById(id: number): Promise<Team> {
    const response = await fetch(`/api/v1/teams/${id}`)

    if (!response.ok) {
        throw new Error('Nie udało się pobrać drużyny')
    }

    return await response.json()

}

export async function getTeamForm(id: number, game: string, limit: number = 5): Promise<TeamForm> {
    const params = new URLSearchParams()

    params.set("game", game)
    params.set("limit", String(limit))

    const response = await fetch(`/api/v1/teams/${id}/form?${params.toString()}`)

    if (!response.ok) {
        throw new Error('Nie udało się pobrać statystyk drużyn')

    }
    const data = await response.json()

    return data
}

export async function getTeamMatchHistory(id: number, game: string): Promise<Match[]> {
    const params = new URLSearchParams()

    params.set("game", game)

    const response = await fetch(`/api/v1/teams/${id}/matches?${params.toString()}`)

    if (!response.ok) {
        throw new Error('Nie udało się pobrać historii meczów drużyny')

    }
    const data = await response.json()

    return data
}



