import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { inscricoesApi, mensagemErroApi } from '../services/api'

export default function MinhasInscricoes() {
  const [inscricoes, setInscricoes] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')
  const [cancelando, setCancelando] = useState(null)

  const carregar = useCallback(async () => {
    try {
      setInscricoes(await inscricoesApi.minhas())
      setErro('')
    } catch (error) {
      setErro(mensagemErroApi(error))
    } finally {
      setCarregando(false)
    }
  }, [])

  useEffect(() => { void Promise.resolve().then(carregar) }, [carregar])

  async function cancelar(id) {
    setCancelando(id)
    setErro('')
    try {
      await inscricoesApi.cancelar(id)
      await carregar()
    } catch (error) {
      setErro(mensagemErroApi(error))
    } finally {
      setCancelando(null)
    }
  }

  return (
    <section className="mx-auto max-w-3xl">
      <h1 className="mb-6 text-center text-2xl font-semibold">Minhas inscrições</h1>
      {erro && <p role="alert" className="mb-4 text-center text-rose-400">{erro}</p>}
      {carregando ? <p className="text-center text-slate-300">Carregando inscrições...</p> : inscricoes.length === 0 ? (
        <p className="rounded-xl border border-slate-700 bg-slate-800/70 p-6 text-center text-slate-300">Você ainda não está inscrito em eventos.</p>
      ) : (
        <ul className="divide-y divide-slate-700 rounded-xl border border-slate-700 bg-slate-800/70">
          {inscricoes.map((inscricao) => (
            <li key={inscricao.id} className="flex flex-col gap-3 p-4 sm:flex-row sm:items-center sm:justify-between">
              <div>
                <Link className="font-semibold text-emerald-400 hover:underline" to={`/eventos/${inscricao.eventoId}`}>{inscricao.tituloEvento}</Link>
                <p className="mt-1 text-sm text-slate-400">Inscrito em {new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short', timeStyle: 'short' }).format(new Date(inscricao.dataInscricao))}</p>
              </div>
              <button className="rounded border border-rose-500/60 px-3 py-2 text-sm text-rose-300 hover:bg-rose-500/10 disabled:opacity-50" disabled={cancelando === inscricao.id} onClick={() => cancelar(inscricao.id)}>
                {cancelando === inscricao.id ? 'Cancelando...' : 'Cancelar inscrição'}
              </button>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
