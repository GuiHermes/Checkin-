import { useEffect, useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { eventosApi, inscricoesApi, mensagemErroApi } from '../services/api'

const campo = 'w-full rounded border border-slate-700 bg-slate-800 px-3 py-2 text-white'

export default function RegistrarParticipante() {
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const [eventos, setEventos] = useState([])
  const [eventoId, setEventoId] = useState(params.get('eventoId') || '')
  const [carregando, setCarregando] = useState(true)
  const [enviando, setEnviando] = useState(false)
  const [erro, setErro] = useState('')
  const eventoSelecionado = eventos.find((evento) => String(evento.id) === eventoId)

  useEffect(() => {
    let ativo = true
    eventosApi.listar()
      .then((dados) => { if (ativo) setEventos(dados) })
      .catch((error) => { if (ativo) setErro(mensagemErroApi(error)) })
      .finally(() => { if (ativo) setCarregando(false) })
    return () => { ativo = false }
  }, [])

  async function handleSubmit(event) {
    event.preventDefault()
    setEnviando(true)
    setErro('')
    try {
      await inscricoesApi.inscrever(eventoId)
      navigate(`/eventos/${eventoId}`)
    } catch (error) {
      setErro(mensagemErroApi(error))
    } finally {
      setEnviando(false)
    }
  }

  return (
    <section className="mx-auto max-w-xl rounded-xl border border-slate-700 bg-slate-800/70 p-6 text-center">
      <h1 className="mb-3 text-2xl font-semibold">Inscrever-se em um evento</h1>
      <p className="mb-6 text-sm text-slate-400">Sua conta será usada para registrar a inscrição.</p>
      {carregando ? <p className="text-slate-300">Carregando eventos...</p> : (
        <form className="space-y-4" onSubmit={handleSubmit}>
          <label className="block space-y-1 text-left">
            <span className="text-sm text-slate-300">Evento</span>
            <select className={campo} value={eventoId} onChange={(event) => setEventoId(event.target.value)} required>
              <option value="">Selecione um evento</option>
              {eventos.map((evento) => <option key={evento.id} value={evento.id} disabled={evento.nParticipantes === 0}>
                {evento.titulo}{evento.nParticipantes === 0 ? ' (vagas esgotadas)' : ''}
              </option>)}
            </select>
          </label>
          {eventoSelecionado && <p className="text-sm text-slate-400">Vagas disponíveis: {eventoSelecionado.nParticipantes ?? 'ilimitadas'}</p>}
          {eventoSelecionado?.maioresDeIdade && <p className="text-sm text-rose-300">Evento para maiores de 18 anos. Sua idade no perfil deve ser 18 ou mais.</p>}
          {erro && <p role="alert" className="text-sm text-rose-400">{erro}</p>}
          <button className="rounded bg-emerald-600 px-4 py-2 font-medium text-white hover:bg-emerald-500 disabled:opacity-50" disabled={enviando || !eventoId || eventoSelecionado?.nParticipantes === 0}>
            {enviando ? 'Confirmando...' : 'Confirmar inscrição'}
          </button>
        </form>
      )}
      {!carregando && eventos.length === 0 && <p className="text-slate-400">Nenhum evento disponível.</p>}
      <Link className="mt-5 block text-sm text-emerald-400 hover:underline" to="/eventos">Voltar aos eventos</Link>
    </section>
  )
}
