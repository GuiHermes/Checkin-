import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem('checkin_token')
  const rotaPublica = config.url?.includes('/auth/login') || config.url?.includes('/auth/registro')
  if (token && !rotaPublica) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use((response) => response, (error) => {
  const rotaAutenticacao = error.config?.url?.includes('/auth/login') || error.config?.url?.includes('/auth/registro')
  if (error.response?.status === 401 && !rotaAutenticacao) {
    sessionStorage.removeItem('checkin_token')
    window.dispatchEvent(new Event('checkin:unauthorized'))
  }
  return Promise.reject(error)
})

export const authApi = {
  cadastrar: async (dados) => (await api.post('/auth/registro', dados)).data,
  entrar: async (dados) => (await api.post('/auth/login', dados)).data,
  atual: async () => (await api.get('/auth/me')).data,
  sair: async () => api.post('/auth/logout'),
}

export const eventosApi = {
  listar: async () => (await api.get('/eventos')).data,
  buscar: async (id) => (await api.get(`/eventos/${id}`)).data,
  criar: async (evento) => (await api.post('/eventos', evento)).data,
  atualizar: async (id, evento) => (await api.put(`/eventos/${id}`, evento)).data,
  excluir: async (id) => api.delete(`/eventos/${id}`),
}

export const inscricoesApi = {
  inscrever: async (eventoId) => (await api.post(`/eventos/${eventoId}/inscricoes`)).data,
  minhas: async () => (await api.get('/inscricoes/minhas')).data,
  participantesDoEvento: async (eventoId) => (await api.get(`/eventos/${eventoId}/inscricoes`)).data,
  cancelar: async (inscricaoId) => api.delete(`/inscricoes/${inscricaoId}`),
}

export function mensagemErroApi(error) {
  if (error.response?.data?.erro) return error.response.data.erro
  if (error.response?.status === 401) return 'E-mail ou senha incorretos. Entre novamente para continuar.'
  if (error.response?.status === 403) return 'Você não tem permissão para realizar esta operação.'
  if (error.response?.status === 404) return 'Evento, inscrição ou usuário não encontrado.'
  if (error.response?.status === 409) return 'Este e-mail ou inscrição já existe, ou o evento está sem vagas.'
  if (error.response?.status === 400) return 'Confira os dados enviados.'
  if (!error.response) return 'Não foi possível conectar ao backend. Confira se ele está em execução.'
  return 'Ocorreu um erro ao comunicar com o backend.'
}

export default api
