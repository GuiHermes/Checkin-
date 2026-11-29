import { useCallback, useEffect, useState } from 'react'
import CardEventos from '../components/CardEventos'
import { useAuth } from '../hooks/useAuth'
import { eventosApi, mensagemErroApi } from '../services/api'

export default function Eventos() {
  const { usuario } = useAuth()
  const [eventos, setEventos] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')
  const [excluindoId, setExcluindoId] = useState(null)

  const carregar = useCallback(async () => {
    try {
      setEventos(await eventosApi.listar())
      setErro('')
    } catch (error) {
      setErro(mensagemErroApi(error))
    } finally {
      setCarregando(false)
    }
  }, [])

  useEffect(() => {
    void Promise.resolve().then(carregar)
    const timer = window.setInterval(carregar, 5000)
    return () => window.clearInterval(timer)
  }, [carregar])

  async function excluir(evento) {
    if (!window.confirm(`Excluir o evento "${evento.titulo}"?`)) return
    setExcluindoId(evento.id)
    setErro('')
    try {
      await eventosApi.excluir(evento.id)
      await carregar()
    } catch (error) {
      setErro(mensagemErroApi(error))
    } finally {
      setExcluindoId(null)
    }
  }

  return (
    <section className="text-center">
      <h1 className="mb-6 text-2xl font-semibold">Eventos</h1>
      {carregando && <p className="text-slate-300">Carregando eventos...</p>}
      {erro && <p role="alert" className="mb-4 text-rose-400">{erro}</p>}
      {!carregando && <CardEventos eventos={eventos} usuario={usuario} aoExcluir={excluir} excluindoId={excluindoId} />}
    </section>
  )
}
