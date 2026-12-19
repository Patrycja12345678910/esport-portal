import type {PageResponse} from "../types/PageResponse.ts";
import type {Tournament} from "../types/Tournament.ts";

export async function getTournamentsPage(page: number, size: number, game: string): Promise<PageResponse<Tournament>> {
    const params = new URLSearchParams()

    params.set("page", String(page))
    params.set("size", String(size))

    if (game !== "all") {
        params.set("game", game)
    }
    const response = await fetch(`/api/v1/tournaments?${params.toString()}`)

    if (!response.ok) {
        throw new Error('Nie udało się pobrać turniejów')

    }
    const data = await response.json()

    return data
}

export async function getAllTournaments(): Promise<Tournament[]> {
    const firstPage = await getTournamentsPage(0, 100, "all")

    const tournaments = [...firstPage.content]

    for(let page = 1; page<firstPage.totalPages;page++) {
        const nextPage = await getTournamentsPage(page, 100, "all")
        tournaments.push(...nextPage.content)
    }

    return tournaments
}

export async function getTournamentById(id: number): Promise<Tournament> {
    const response = await fetch(`/api/v1/tournaments/${id}`)

    if (!response.ok) {
        throw new Error('Nie udało się pobrać turnieju')
    }

    return await response.json()

}
