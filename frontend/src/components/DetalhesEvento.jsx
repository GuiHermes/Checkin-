import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import { eventosApi, inscricoesApi, mensagemErroApi } from '../services/api'

function Informacao({ titulo, valor }) {
  return <div className="rounded-lg border border-slate-700 bg-slate-900/60 p-3"><dt className="text-sm text-slate-400">{titulo}</dt><dd className="mt-1 font-medium text-slate-100">{valor ?? 'Não informado'}</dd></div>
}

export default function DetalhesEventos() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { usuario } = useAuth()
  const [evento, setEvento] = useState(null)
  const [eventoCarregadoId, setEventoCarregadoId] = useState(null)
  const [minhaInscricao, setMinhaInscricao] = useState(null)
  const [participantes, setParticipantes] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [processando, setProcessando] = useState(false)
  const [erro, setErro] = useState('')

  const carregar = useCallback(async () => {
    const dados = await eventosApi.buscar(id)
    setEvento(dados)
    setEventoCarregadoId(id)
    setErro('')
    if (!usuario) {
      setMinhaInscricao(null)
      setParticipantes([])
      return
    }
    const eProprietario = dados.proprietario?.id === usuario.id
    const tarefas = [inscricoesApi.minhas()]
    if (eProprietario) tarefas.push(inscricoesApi.participantesDoEvento(id))
    const resultados = await Promise.allSettled(tarefas)
    if (resultados[0].status === 'fulfilled') {
      setMinhaInscricao(resultados[0].value.find((inscricao) => inscricao.eventoId === Number(id)) || null)
    }
    if (eProprietario && resultados[1]?.status === 'fulfilled') setParticipantes(resultados[1].value)
  }, [id, usuario])

  useEffect(() => {
    let ativo = true
    void Promise.resolve().then(carregar)
      .catch((error) => { if (ativo) setErro(mensagemErroApi(error)) })
      .finally(() => { if (ativo) setCarregando(false) })
    return () => { ativo = false }
  }, [carregar])

  async function executar(acao) {
    setProcessando(true)
    setErro('')
    try {
      await acao()
      await carregar()
    } catch (error) {
      setErro(mensagemErroApi(error))
    } finally {
      setProcessando(false)
    }
  }

  async function excluirEvento() {
    if (!window.confirm(`Excluir o evento "${evento.titulo}"?`)) return
    setProcessando(true)
    setErro('')
    try {
      await eventosApi.excluir(evento.id)
      navigate('/eventos')
    } catch (error) {
      setErro(mensagemErroApi(error))
    } finally {
      setProcessando(false)
    }
  }

  if (carregando || (eventoCarregadoId !== id && !erro)) return <p className="text-center text-slate-300">Carregando evento...</p>
  if (!evento || eventoCarregadoId !== id) return <section className="mx-auto max-w-xl p-8 text-center"><h1 className="text-2xl font-bold">Evento não encontrado</h1><p role="alert" className="mt-2 text-rose-400">{erro}</p><Link className="mt-5 inline-block text-emerald-400" to="/eventos">Voltar aos eventos</Link></section>

  const eProprietario = usuario && evento.proprietario?.id === usuario.id
  const vagasEsgotadas = evento.nParticipantes === 0

  return (
    <section className="mx-auto max-w-3xl">
      <Link to="/eventos" className="text-sm text-slate-300 hover:text-emerald-400">Voltar para eventos</Link>
      <article className="mt-3 rounded-xl border border-slate-700 bg-slate-800/70 p-6 shadow-lg sm:p-8">
        <div className="text-center">
          <p className="text-sm font-medium text-emerald-400">Detalhes do evento</p>
          <h1 className="mt-2 text-3xl font-bold text-white">{evento.titulo}</h1>
          {evento.maioresDeIdade && <span className="mt-3 inline-block rounded-full border border-rose-400/30 bg-rose-400/10 px-3 py-1 text-sm text-rose-300">Exclusivo para maiores de 18 anos</span>}
        </div>
        {evento.descricao && <p className="mt-5 whitespace-pre-wrap text-slate-300">{evento.descricao}</p>}
        <dl className="mt-5 grid gap-3 sm:grid-cols-2">
          <Informacao titulo="Organizador" valor={evento.orgEvento} />
          <Informacao titulo="Proprietário" valor={evento.proprietario?.nome || 'Evento legado'} />
          <Informacao titulo="Local" valor={evento.local} />
          <Informacao titulo="Data" valor={`${evento.data}${evento.horario ? ` às ${evento.horario}` : ''}`} />
          <Informacao titulo="Vagas disponíveis" valor={evento.nParticipantes ?? 'Ilimitadas'} />
          <Informacao titulo="Inscritos" valor={evento.inscritos} />
        </dl>

        {erro && <p role="alert" className="mt-4 text-center text-rose-400">{erro}</p>}
        <div className="mt-5 flex flex-wrap justify-center gap-3 border-t border-slate-700 pt-5">
          {!usuario && <Link className="rounded-xl bg-emerald-600 px-4 py-2 font-semibold text-white hover:bg-emerald-700" to="/login" state={{ from: { pathname: `/eventos/${id}` } }}>Entre para se inscrever</Link>}
          {usuario && !minhaInscricao && <button className="rounded-xl bg-emerald-600 px-4 py-2 font-semibold text-white hover:bg-emerald-700 disabled:opacity-50" disabled={processando || vagasEsgotadas} onClick={() => executar(() => inscricoesApi.inscrever(id))}>{vagasEsgotadas ? 'Vagas esgotadas' : processando ? 'Processando...' : 'Inscrever-se'}</button>}
          {minhaInscricao && <button className="rounded-xl border border-rose-500 px-4 py-2 font-semibold text-rose-300 hover:bg-rose-500/10 disabled:opacity-50" disabled={processando} onClick={() => executar(() => inscricoesApi.cancelar(minhaInscricao.id))}>{processando ? 'Processando...' : 'Cancelar minha inscrição'}</button>}
          {eProprietario && <Link className="rounded-xl border border-slate-600 px-4 py-2 hover:border-emerald-500" to={`/eventos/${evento.id}/editar`}>Editar evento</Link>}
          {eProprietario && <button className="rounded-xl border border-rose-500 px-4 py-2 text-rose-300 hover:bg-rose-500/10 disabled:opacity-50" disabled={processando} onClick={excluirEvento}>Excluir evento</button>}
        </div>

        {eProprietario && (
          <section className="mt-6 border-t border-slate-700 pt-5">
            <h2 className="text-xl font-semibold">Participantes inscritos ({participantes.length})</h2>
            {participantes.length === 0 ? <p className="mt-3 text-slate-400">Ainda não há inscrições.</p> : (
              <ul className="mt-3 divide-y divide-slate-700 rounded-lg border border-slate-700">
                {participantes.map((pessoa) => (
                  <li key={pessoa.inscricaoId} className="flex flex-col gap-2 p-3 sm:flex-row sm:items-center sm:justify-between">
                    <div><p className="font-medium">{pessoa.nome}</p><p className="text-sm text-slate-400">{pessoa.email}{pessoa.idade == null ? '' : ` · ${pessoa.idade} anos`}</p><p className="text-xs text-slate-500">Inscrito em {new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short', timeStyle: 'short' }).format(new Date(pessoa.dataInscricao))}</p></div>
                    <button className="rounded border border-rose-500/60 px-3 py-1 text-sm text-rose-300 hover:bg-rose-500/10 disabled:opacity-50" disabled={processando} onClick={() => executar(() => inscricoesApi.cancelar(pessoa.inscricaoId))}>Remover</button>
                  </li>
                ))}
              </ul>
            )}
          </section>
        )}
      </article>
    </section>
  )
}
