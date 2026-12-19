import type {Match} from '../types/Match'
import type {PageResponse} from '../types/PageResponse';

export async function getMatches(): Promise<Match[]> {
    const response = await fetch('/api/v1/matches')

    if (!response.ok) {
        throw new Error('Nie udało się pobrać meczów')
    }

    const data = await response.json()

    return data.content
}

export async function getMatchesPage(page: number, game: string, tournamentId: string, date: string): Promise<PageResponse<Match>> {
    const params = new URLSearchParams()

    params.set("page", String(page))
    params.set("size", "20")

    if (game !== "all") {
        params.set("game", game)
    }

    if (tournamentId !== "all") {
        params.set("tournamentId", tournamentId)
    }

    if (date !== "") {
        params.set("date", date)
    }

    const response = await fetch(`/api/v1/matches?${params.toString()}`)

    if (!response.ok) {
        throw new Error('Nie udało się pobrać meczów')
    }

    const data = await response.json()

    return data

}

export async function getMatchById(id: number): Promise<Match> {
    const response = await fetch(`/api/v1/matches/${id}`)

    if (!response.ok) {
        throw new Error('Nie udało się pobrać meczu')
    }

    return await response.json()
}

export async function getMatchesByStatus(status: string): Promise<Match[]> {
    const params = new URLSearchParams()

    params.set("status", status)
    params.set("size", "20")
    params.set("sort", status === "not_started"
        ? "scheduledAt,asc"
        : "scheduledAt,desc")

    const response = await fetch(`/api/v1/matches?${params.toString()}`)

    if (!response.ok) {
        throw new Error('Nie udało się pobrać meczu')
    }
    const data = await response.json()

    return data.content


}