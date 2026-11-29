import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'

export default function RotaProtegida({ children }) {
  const { usuario, carregando } = useAuth()
  const location = useLocation()

  if (carregando) return <p className="text-center text-slate-300">Verificando sessão...</p>
  if (!usuario) return <Navigate to="/login" replace state={{ from: location }} />
  return children
}
