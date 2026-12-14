import { useState } from 'react'
import { listarProductos } from '../services/api'
import { AuthContext } from './AuthContext'

const CLAVE = 'sesion'

export function AuthProvider({ children }) {
  const [sesion, setSesion] = useState(() => {
    const guardada = sessionStorage.getItem(CLAVE)
    return guardada ? JSON.parse(guardada) : null
  })

  async function login(usuario, password) {
    const credenciales = btoa(`${usuario}:${password}`)
    // La API usa HTTP Basic y no tiene endpoint de login:
    // si las credenciales son incorrectas esta llamada lanza un error 401.
    await listarProductos(credenciales)
    const nuevaSesion = { usuario, credenciales }
    sessionStorage.setItem(CLAVE, JSON.stringify(nuevaSesion))
    setSesion(nuevaSesion)
  }

  function logout() {
    sessionStorage.removeItem(CLAVE)
    setSesion(null)
  }

  return (
    <AuthContext.Provider value={{ sesion, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}
