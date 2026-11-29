import { useCallback, useEffect, useMemo, useState } from 'react'
import AuthContext from './AuthContext.js'
import { authApi } from '../services/api'

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(null)
  const [carregando, setCarregando] = useState(() => Boolean(sessionStorage.getItem('checkin_token')))

  useEffect(() => {
    let ativo = true
    const limparUsuario = () => { if (ativo) setUsuario(null) }
    window.addEventListener('checkin:unauthorized', limparUsuario)
    const token = sessionStorage.getItem('checkin_token')
    if (!token) {
      return () => { ativo = false; window.removeEventListener('checkin:unauthorized', limparUsuario) }
    }

    authApi.atual()
      .then((perfil) => { if (ativo) setUsuario(perfil) })
      .catch(() => {
        sessionStorage.removeItem('checkin_token')
        if (ativo) setUsuario(null)
      })
      .finally(() => { if (ativo) setCarregando(false) })

    return () => { ativo = false; window.removeEventListener('checkin:unauthorized', limparUsuario) }
  }, [])

  const salvarSessao = useCallback((resposta) => {
    sessionStorage.setItem('checkin_token', resposta.token)
    setUsuario(resposta.usuario)
  }, [])

  const entrar = useCallback(async (dados) => salvarSessao(await authApi.entrar(dados)), [salvarSessao])
  const cadastrar = useCallback(async (dados) => salvarSessao(await authApi.cadastrar(dados)), [salvarSessao])
  const sair = useCallback(async () => {
    try { await authApi.sair() } catch { /* remove a sessão local mesmo sem rede */ }
    sessionStorage.removeItem('checkin_token')
    setUsuario(null)
  }, [])

  const valor = useMemo(() => ({ usuario, carregando, entrar, cadastrar, sair }), [usuario, carregando, entrar, cadastrar, sair])
  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>
}
