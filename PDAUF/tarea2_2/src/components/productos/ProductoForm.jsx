import { useState } from 'react'

const CATEGORIAS = ['Alimentación', 'Bebidas', 'Droguería', 'Lácteos']
const VACIO = { nombre: '', descripcion: '', precio: '', stock: '', categoria: CATEGORIAS[0] }

export default function ProductoForm({ producto, onGuardar, onCancelar }) {
  const [datos, setDatos] = useState(
    producto ? { ...producto, descripcion: producto.descripcion ?? '' } : VACIO,
  )

  function handleChange(e) {
    const { name, value } = e.target
    setDatos({ ...datos, [name]: value })
  }

  async function handleSubmit(e) {
    e.preventDefault()
    const ok = await onGuardar({
      nombre: datos.nombre,
      descripcion: datos.descripcion,
      precio: datos.precio === '' ? null : Number(datos.precio),
      stock: datos.stock === '' ? null : Number(datos.stock),
      categoria: datos.categoria,
    })
    if (ok && !producto) {
      setDatos(VACIO)
    }
  }

  return (
    <form className="producto-form" onSubmit={handleSubmit}>
      <h2>{producto ? `Editar "${producto.nombre}"` : 'Nuevo producto'}</h2>
      <input name="nombre" placeholder="Nombre" value={datos.nombre} onChange={handleChange} />
      <input name="descripcion" placeholder="Descripción" value={datos.descripcion} onChange={handleChange} />
      <input name="precio" type="number" step="0.01" placeholder="Precio" value={datos.precio} onChange={handleChange} />
      <input name="stock" type="number" placeholder="Stock" value={datos.stock} onChange={handleChange} />
      <select name="categoria" value={datos.categoria} onChange={handleChange}>
        {CATEGORIAS.map((c) => (
          <option key={c}>{c}</option>
        ))}
      </select>
      <button type="submit">{producto ? 'Guardar cambios' : 'Añadir'}</button>
      {producto && (
        <button type="button" onClick={onCancelar}>
          Cancelar
        </button>
      )}
    </form>
  )
}