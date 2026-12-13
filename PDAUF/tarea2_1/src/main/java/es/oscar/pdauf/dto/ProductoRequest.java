package es.oscar.pdauf.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductoRequest(
		@NotBlank @Size(max = 100) String nombre,
		@Size(max = 500) String descripcion,
		@NotNull @DecimalMin("0.00") BigDecimal precio,
		@NotNull @Min(0) Integer stock,
		@NotBlank @Size(max = 30) String categoria) {
}
