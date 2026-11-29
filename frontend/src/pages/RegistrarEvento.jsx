import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { eventosApi, mensagemErroApi } from '../services/api'

const campo = 'w-full rounded border border-slate-700 bg-slate-800 px-3 py-2 text-white'

export default function RegistrarEvento() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [evento, setEvento] = useState(null)
  const [carregando, setCarregando] = useState(Boolean(id))
  const [enviando, setEnviando] = useState(false)
  const [erro, setErro] = useState('')

  useEffect(() => {
    if (!id) return
    let ativo = true
    eventosApi.buscar(id)
      .then((dados) => { if (ativo) setEvento(dados) })
      .catch((error) => { if (ativo) setErro(mensagemErroApi(error)) })
      .finally(() => { if (ativo) setCarregando(false) })
    return () => { ativo = false }
  }, [id])

  async function handleSubmit(eventForm) {
    eventForm.preventDefault()
    const dados = new FormData(eventForm.currentTarget)
    const payload = {
      titulo: dados.get('titulo').trim(),
      descricao: dados.get('descricao').trim() || null,
      nParticipantes: dados.get('nParticipantes') === '' ? null : Number(dados.get('nParticipantes')),
      orgEvento: dados.get('orgEvento').trim(),
      data: dados.get('data'),
      horario: dados.get('horario') || null,
      local: dados.get('local').trim(),
      maioresDeIdade: dados.get('maioresDeIdade') === 'on',
    }
    setEnviando(true)
    setErro('')
    try {
      const salvo = id ? await eventosApi.atualizar(id, payload) : await eventosApi.criar(payload)
      navigate(`/eventos/${salvo.id}`)
    } catch (error) {
      setErro(mensagemErroApi(error))
    } finally {
      setEnviando(false)
    }
  }

  if (carregando) return <p className="text-center text-slate-300">Carregando evento...</p>
  if (id && !evento) return <p role="alert" className="text-center text-rose-400">{erro || 'Evento não encontrado.'}</p>

  return (
    <section className="mx-auto flex max-w-xl flex-col items-center text-center">
      <h1 className="mb-6 text-2xl font-semibold">{id ? 'Editar evento' : 'Cadastro de evento'}</h1>
      <form className="w-full space-y-4" onSubmit={handleSubmit}>
        <label className="block space-y-1 text-left"><span className="text-sm text-slate-300">Nome do evento</span><input className={campo} type="text" name="titulo" maxLength="150" defaultValue={evento?.titulo || ''} required /></label>
        <label className="block space-y-1 text-left"><span className="text-sm text-slate-300">Descrição</span><textarea className={campo} name="descricao" maxLength="2000" rows="3" defaultValue={evento?.descricao || ''} /></label>
        <label className="block space-y-1 text-left"><span className="text-sm text-slate-300">Organizador</span><input className={campo} type="text" name="orgEvento" maxLength="150" defaultValue={evento?.orgEvento || ''} required /></label>
        <label className="block space-y-1 text-left"><span className="text-sm text-slate-300">Vagas disponíveis</span><input className={campo} type="number" name="nParticipantes" min="0" defaultValue={evento?.nParticipantes ?? ''} /></label>
        <label className="block space-y-1 text-left"><span className="text-sm text-slate-300">Data</span><input className={campo} type="date" name="data" defaultValue={evento?.data || ''} required /></label>
        <label className="block space-y-1 text-left"><span className="text-sm text-slate-300">Horário</span><input className={campo} type="time" name="horario" defaultValue={evento?.horario || ''} /></label>
        <label className="block space-y-1 text-left"><span className="text-sm text-slate-300">Local</span><input className={campo} type="text" name="local" maxLength="200" defaultValue={evento?.local || ''} required /></label>
        <label className="flex items-center gap-3 text-left text-sm text-slate-300"><input className="h-4 w-4 accent-emerald-500" type="checkbox" name="maioresDeIdade" defaultChecked={evento?.maioresDeIdade || false} />Evento exclusivo para maiores de 18 anos</label>
        {erro && <p role="alert" className="text-sm text-rose-400">{erro}</p>}
        <button className="rounded bg-emerald-600 px-4 py-2 font-medium text-white hover:bg-emerald-500 disabled:opacity-60" disabled={enviando}>
          {enviando ? 'Salvando...' : id ? 'Salvar alterações' : 'Cadastrar evento'}
        </button>
      </form>
    </section>
  )
}
