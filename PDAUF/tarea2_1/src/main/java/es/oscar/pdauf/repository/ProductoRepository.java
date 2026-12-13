package es.oscar.pdauf.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import es.oscar.pdauf.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
}
