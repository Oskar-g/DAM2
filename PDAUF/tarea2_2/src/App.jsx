import Login from './components/Login'
import Productos from './components/productos/Productos'
import { useAuth } from './context/useAuth'
import './App.css'

export default function App() {
  const { sesion, logout } = useAuth()

  return (
    <div className="app">
      <header className="cabecera">
        <h1>Tienda</h1>
        {sesion && (
          <div>
            <span>Hola, {sesion.usuario}</span>
            <button onClick={logout}>Cerrar sesión</button>
          </div>
        )}
      </header>
      <main>{sesion ? <Productos /> : <Login />}</main>
    </div>
  )
}