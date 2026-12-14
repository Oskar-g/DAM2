import { useEffect, useState } from 'react'
import { useAuth } from '../../context/useAuth'
import {
  actualizarProducto,
  crearProducto,
  eliminarProducto,
  listarProductos,
} from '../../services/api'
import ProductoFila from './ProductoFila'
import ProductoForm from './ProductoForm'
import './Productos.css'

export default function Productos() {
  const { sesion, logout } = useAuth()
  const [productos, setProductos] = useState([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState(null)
  const [filtro, setFiltro] = useState('')
  const [editando, setEditando] = useState(null)

  function gestionarError(err) {
    if (err.status === 401) {
      logout()
    } else {
      setError(err)
    }
  }

  useEffect(() => {
    listarProductos(sesion.credenciales)
      .then(setProductos)
      .catch((err) => (err.status === 401 ? logout() : setError(err)))
      .finally(() => setCargando(false))
  }, [sesion.credenciales, logout])

  async function guardar(datos) {
    setError(null)
    try {
      if (editando) {
        const actualizado = await actualizarProducto(sesion.credenciales, editando.id, datos)
        setProductos(productos.map((p) => (p.id === actualizado.id ? actualizado : p)))
        setEditando(null)
      } else {
        const nuevo = await crearProducto(sesion.credenciales, datos)
        setProductos([...productos, nuevo])
      }
      return true
    } catch (err) {
      gestionarError(err)
      return false
    }
  }

  async function eliminar(producto) {
    if (!window.confirm(`¿Eliminar "${producto.nombre}"?`)) {
      return
    }
    setError(null)
    try {
      await eliminarProducto(sesion.credenciales, producto.id)
      setProductos(productos.filter((p) => p.id !== producto.id))
    } catch (err) {
      gestionarError(err)
    }
  }

  function handleKeyUp(e) {
    if (e.key === 'Escape') {
      setFiltro('')
    }
  }

  const texto = filtro.toLowerCase()
  const visibles = productos.filter(
    (p) => p.nombre.toLowerCase().includes(texto) || p.categoria.toLowerCase().includes(texto),
  )

  return (
    <section className="productos">
      <ProductoForm
        key={editando?.id ?? 'nuevo'}
        producto={editando}
        onGuardar={guardar}
        onCancelar={() => setEditando(null)}
      />

      {error && (
        <div className="error">
          <p>{error.message}</p>
          {error.errores && (
            <ul>
              {Object.entries(error.errores).map(([campo, mensaje]) => (
                <li key={campo}>
                  {campo}: {mensaje}
                </li>
              ))}
            </ul>
          )}
        </div>
      )}

      <input
        className="buscador"
        placeholder="Buscar por nombre o categoría (Esc para limpiar)"
        value={filtro}
        onChange={(e) => setFiltro(e.target.value)}
        onKeyUp={handleKeyUp}
      />

      {cargando ? (
        <p>Cargando productos…</p>
      ) : visibles.length === 0 ? (
        <p>No hay productos que mostrar.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Nombre</th>
              <th>Categoría</th>
              <th>Precio</th>
              <th>Stock</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {visibles.map((p) => (
              <ProductoFila
                key={p.id}
                producto={p}
                seleccionado={editando?.id === p.id}
                onEditar={setEditando}
                onEliminar={eliminar}
              />
            ))}
          </tbody>
        </table>
      )}

      <p className="resumen">
        Mostrando {visibles.length} de {productos.length} productos
      </p>
    </section>
  )
}