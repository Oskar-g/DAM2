const API_URL = 'http://localhost:8080/api/productos'

export class ApiError extends Error {
  constructor(status, mensaje, errores) {
    super(mensaje)
    this.status = status
    this.errores = errores
  }
}

const MENSAJES = {
  401: 'Usuario o contraseña incorrectos',
  403: 'No tienes permisos para hacer esta operación',
}

async function peticion(credenciales, url, opciones = {}) {
  const respuesta = await fetch(url, {
    ...opciones,
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Basic ${credenciales}`,
    },
  })

  if (!respuesta.ok) {
    const cuerpo = await respuesta.json().catch(() => ({}))
    const mensaje = MENSAJES[respuesta.status] ?? cuerpo.detail ?? 'Error en la petición'
    throw new ApiError(respuesta.status, mensaje, cuerpo.errores)
  }

  return respuesta.status === 204 ? null : respuesta.json()
}

export function listarProductos(credenciales) {
  return peticion(credenciales, API_URL)
}

export function crearProducto(credenciales, producto) {
  return peticion(credenciales, API_URL, {
    method: 'POST',
    body: JSON.stringify(producto),
  })
}

export function actualizarProducto(credenciales, id, producto) {
  return peticion(credenciales, `${API_URL}/${id}`, {
    method: 'PUT',
    body: JSON.stringify(producto),
  })
}

export function eliminarProducto(credenciales, id) {
  return peticion(credenciales, `${API_URL}/${id}`, { method: 'DELETE' })
}