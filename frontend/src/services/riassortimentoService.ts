import axios from 'axios'
import { API_URL } from './apiConfig'
import { authHeaders } from './authService'
import type { SuggerimentoDTO } from '../entities/riassortimento'

export async function getSuggerimenti(): Promise<SuggerimentoDTO[]> {
    const res = await axios.get<SuggerimentoDTO[]>(`${API_URL}/api/riassortimento`, {
        headers: authHeaders(),
    })
    return res.data
}
