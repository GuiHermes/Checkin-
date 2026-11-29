import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import { mensagemErroApi } from '../services/api'

const campo = 'w-full rounded border border-slate-700 bg-slate-800 px-3 py-2 text-white'

export default function Login() {
  const { entrar } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    setEnviando(true)
    setErro('')
    try {
      await entrar({ email: form.get('email').trim(), senha: form.get('senha') })
      const destino = location.state?.from
      navigate(destino ? `${destino.pathname}${destino.search || ''}` : '/', { replace: true })
    } catch (error) {
      setErro(mensagemErroApi(error))
    } finally {
      setEnviando(false)
    }
  }

  return (
    <section className="mx-auto max-w-md rounded-xl border border-slate-700 bg-slate-800/70 p-6">
      <h1 className="mb-6 text-center text-2xl font-semibold">Entrar no Checkin+</h1>
      <form className="space-y-4" onSubmit={handleSubmit}>
        <label className="block space-y-1"><span className="text-sm text-slate-300">E-mail</span><input className={campo} type="email" name="email" autoComplete="email" required /></label>
        <label className="block space-y-1"><span className="text-sm text-slate-300">Senha</span><input className={campo} type="password" name="senha" autoComplete="current-password" required /></label>
        {erro && <p role="alert" className="text-sm text-rose-400">{erro}</p>}
        <button className="w-full rounded bg-emerald-600 px-4 py-2 font-medium text-white hover:bg-emerald-500 disabled:opacity-60" disabled={enviando}>
          {enviando ? 'Entrando...' : 'Entrar'}
        </button>
      </form>
      <p className="mt-5 text-center text-sm text-slate-400">Ainda não tem conta? <Link className="text-emerald-400 hover:underline" to="/cadastro">Criar conta</Link></p>
    </section>
  )
}
