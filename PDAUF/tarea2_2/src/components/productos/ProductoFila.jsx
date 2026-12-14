const STOCK_MINIMO = 10

export default function ProductoFila({ producto, seleccionado, onEditar, onEliminar }) {
  const clases = []
  if (producto.stock < STOCK_MINIMO) clases.push('stock-bajo')
  if (seleccionado) clases.push('seleccionado')

  return (
    <tr className={clases.join(' ')}>
      <td>
        {producto.nombre}
        {producto.descripcion && <small>{producto.descripcion}</small>}
      </td>
      <td>{producto.categoria}</td>
      <td>{producto.precio.toFixed(2)} €</td>
      <td>{producto.stock === 0 ? <span className="agotado">Agotado</span> : producto.stock}</td>
      <td className="acciones">
        <button onClick={() => onEditar(producto)}>Editar</button>
        <button className="peligro" onClick={() => onEliminar(producto)}>
          Eliminar
        </button>
      </td>
    </tr>
  )
}
