package es.oscar.pdauf.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.oscar.pdauf.dto.ProductoRequest;
import es.oscar.pdauf.model.Producto;
import es.oscar.pdauf.repository.ProductoRepository;
import jakarta.persistence.EntityNotFoundException;

@Service
public class ProductoService {

	private final ProductoRepository repositorio;

	public ProductoService(ProductoRepository repositorio) {
		this.repositorio = repositorio;
	}

	public List<Producto> listar() {
		return repositorio.findAll();
	}

	public Producto obtener(Long id) {
	    return repositorio.findById(id)
	            .orElseThrow(() -> new EntityNotFoundException("No existe el producto " + id));
	}

	@Transactional
	public Producto crear(ProductoRequest datos) {
		Producto producto = new Producto();
		copiar(datos, producto);
		return repositorio.save(producto);
	}

	@Transactional
	public Producto actualizar(Long id, ProductoRequest datos) {
		Producto producto = obtener(id);
		copiar(datos, producto);
		return repositorio.save(producto);
	}

	@Transactional
	public void eliminar(Long id) {
		repositorio.delete(obtener(id));
	}

	private void copiar(ProductoRequest datos, Producto producto) {
		producto.setNombre(datos.nombre());
		producto.setDescripcion(datos.descripcion());
		producto.setPrecio(datos.precio());
		producto.setStock(datos.stock());
		producto.setCategoria(datos.categoria());
	}
}
