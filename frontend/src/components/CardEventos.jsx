import { Link } from 'react-router-dom'

export default function CardEventos({ eventos, usuario, aoExcluir, excluindoId }) {
  if (eventos.length === 0) return <p className="rounded-xl border border-slate-700 bg-slate-800/70 p-6 text-slate-300">Nenhum evento cadastrado.</p>

  return (
    <div className="grid grid-cols-1 gap-4 text-left sm:grid-cols-2 xl:grid-cols-3">
      {eventos.map((evento) => {
        const eProprietario = usuario && evento.proprietario?.id === usuario.id
        const vagasEsgotadas = evento.nParticipantes === 0
        return (
          <article key={evento.id} className={`flex flex-col gap-3 rounded-xl border bg-slate-800/70 p-5 shadow-lg ${vagasEsgotadas ? 'border-rose-500/60' : 'border-slate-700'}`}>
            <h2 className="border-b border-slate-700 pb-3 text-xl font-bold text-emerald-400">{evento.titulo}</h2>
            <span className={`w-fit rounded-full px-3 py-1 text-sm font-semibold ${vagasEsgotadas ? 'bg-rose-400/15 text-rose-300' : 'bg-emerald-400/15 text-emerald-300'}`}>
              Vagas: {evento.nParticipantes ?? 'Ilimitadas'}
            </span>
            <p className="text-slate-200"><span className="text-slate-400">Organizador:</span> {evento.orgEvento}</p>
            <p className="text-slate-200"><span className="text-slate-400">Local:</span> {evento.local}</p>
            <p className="text-slate-200"><span className="text-slate-400">Data:</span> {evento.data}{evento.horario ? ` às ${evento.horario}` : ''}</p>
            {evento.maioresDeIdade && <span className="w-fit rounded-full border border-rose-400/30 bg-rose-400/10 px-3 py-1 text-sm text-rose-300">Somente maiores de 18 anos</span>}
            <Link className="mt-auto rounded-xl bg-emerald-600 p-2 text-center font-bold text-white hover:bg-emerald-700" to={`/eventos/${evento.id}`}>Ver evento</Link>
            {eProprietario && (
              <div className="flex gap-2">
                <Link className="flex-1 rounded border border-slate-600 p-2 text-center text-sm hover:border-emerald-500" to={`/eventos/${evento.id}/editar`}>Editar</Link>
                <button className="flex-1 rounded border border-rose-500/60 p-2 text-sm text-rose-300 hover:bg-rose-500/10 disabled:opacity-50" onClick={() => aoExcluir(evento)} disabled={excluindoId === evento.id}>
                  {excluindoId === evento.id ? 'Excluindo...' : 'Excluir'}
                </button>
              </div>
            )}
          </article>
        )
      })}
    </div>
  )
}
