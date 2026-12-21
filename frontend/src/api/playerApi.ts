import type { Player } from '../types/Player'
import type { PageResponse } from '../types/PageResponse'

export async function getPlayersPage(page: number, size: number, teamId: string, nickname: string, nationality: string): Promise<PageResponse<Player>> {
    const params = new URLSearchParams()

    params.set("page", String(page))
    params.set("size", String(size))

    if (teamId !== "all") {
        params.set("teamId", teamId)
    }

    if (nickname.trim() !== "") {
        params.set("nickname", nickname.trim())
    }

    if (nationality.trim() !== "") {
        params.set("nationality", nationality.trim())
    }
    const response = await fetch(`/api/v1/players?${params.toString()}`)

    if (!response.ok) {
        throw new Error('Nie udało się pobrać zawodników')

    }
    const data = await response.json()

    return data

}

export async function getPlayerById(id: number): Promise<Player> {
    const response = await fetch(`/api/v1/players/${id}`)

    if (!response.ok) {
        throw new Error('Nie udało się pobrać zawodnika')
    }

    return await response.json()
}