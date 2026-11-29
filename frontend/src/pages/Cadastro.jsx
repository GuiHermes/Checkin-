import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import { mensagemErroApi } from '../services/api'

const campo = 'w-full rounded border border-slate-700 bg-slate-800 px-3 py-2 text-white'

export default function Cadastro() {
  const { cadastrar } = useAuth()
  const navigate = useNavigate()
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const senha = form.get('senha')
    if (senha !== form.get('confirmarSenha')) {
      setErro('As senhas não coincidem.')
      return
    }

    setEnviando(true)
    setErro('')
    try {
      await cadastrar({
        nome: form.get('nome').trim(),
        email: form.get('email').trim(),
        senha,
        idade: form.get('idade') ? Number(form.get('idade')) : null,
      })
      navigate('/', { replace: true })
    } catch (error) {
      setErro(mensagemErroApi(error))
    } finally {
      setEnviando(false)
    }
  }

  return (
    <section className="mx-auto max-w-md rounded-xl border border-slate-700 bg-slate-800/70 p-6">
      <h1 className="mb-6 text-center text-2xl font-semibold">Criar conta</h1>
      <form className="space-y-4" onSubmit={handleSubmit}>
        <label className="block space-y-1"><span className="text-sm text-slate-300">Nome</span><input className={campo} type="text" name="nome" maxLength="150" autoComplete="name" required /></label>
        <label className="block space-y-1"><span className="text-sm text-slate-300">E-mail</span><input className={campo} type="email" name="email" maxLength="254" autoComplete="email" required /></label>
        <label className="block space-y-1"><span className="text-sm text-slate-300">Idade (opcional)</span><input className={campo} type="number" name="idade" min="0" /></label>
        <label className="block space-y-1"><span className="text-sm text-slate-300">Senha (mínimo 8 caracteres)</span><input className={campo} type="password" name="senha" minLength="8" maxLength="100" autoComplete="new-password" required /></label>
        <label className="block space-y-1"><span className="text-sm text-slate-300">Confirmar senha</span><input className={campo} type="password" name="confirmarSenha" minLength="8" maxLength="100" autoComplete="new-password" required /></label>
        {erro && <p role="alert" className="text-sm text-rose-400">{erro}</p>}
        <button className="w-full rounded bg-emerald-600 px-4 py-2 font-medium text-white hover:bg-emerald-500 disabled:opacity-60" disabled={enviando}>
          {enviando ? 'Criando conta...' : 'Criar conta'}
        </button>
      </form>
      <p className="mt-5 text-center text-sm text-slate-400">Já tem conta? <Link className="text-emerald-400 hover:underline" to="/login">Entrar</Link></p>
    </section>
  )
}
