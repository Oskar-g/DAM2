package ejercicio2;

import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

// ## CORRECCION ## Usando JAXB, los record ya no me sirven así que hago una estructura de clases

@XmlRootElement(name = "ventasarticulos")
@XmlAccessorType(XmlAccessType.FIELD)
public class VentasArticulos {

	@XmlElement(name = "articulo")
	private List<Articulo> articulos = new ArrayList<>();

	public List<Articulo> getArticulos() {
		return articulos;
	}

	public void setArticulos(List<Articulo> articulos) {
		this.articulos = articulos;
	}

	@XmlAccessorType(XmlAccessType.FIELD)
	public static class Articulo {

		@XmlElement(name = "artic")
		private Artic artic;

		@XmlElementWrapper(name = "ventas")
		@XmlElement(name = "venta")
		private List<Venta> ventas = new ArrayList<>();

		public Artic getArtic() {
			return artic;
		}

		public void setArtic(Artic artic) {
			this.artic = artic;
		}

		public List<Venta> getVentas() {
			return ventas;
		}

		public void setVentas(List<Venta> ventas) {
			this.ventas = ventas;
		}
	}

	@XmlAccessorType(XmlAccessType.FIELD)
	@XmlType(propOrder = {"codigo", "denominacion", "stock", "precio"})
	public static class Artic {

		private String codigo;
		private String denominacion;
		private int stock;
		private double precio;

		public String getCodigo() {
			return codigo;
		}

		public void setCodigo(String codigo) {
			this.codigo = codigo;
		}

		public String getDenominacion() {
			return denominacion;
		}

		public void setDenominacion(String denominacion) {
			this.denominacion = denominacion;
		}

		public int getStock() {
			return stock;
		}

		public void setStock(int stock) {
			this.stock = stock;
		}

		public double getPrecio() {
			return precio;
		}

		public void setPrecio(double precio) {
			this.precio = precio;
		}
	}

	@XmlAccessorType(XmlAccessType.FIELD)
	@XmlType(propOrder = {"numventa", "unidades", "nombrecliente", "fecha"})
	public static class Venta {

		private int numventa;
		private int unidades;
		private String nombrecliente;
		private String fecha;

		public int getNumventa() {
			return numventa;
		}

		public void setNumventa(int numventa) {
			this.numventa = numventa;
		}

		public int getUnidades() {
			return unidades;
		}

		public void setUnidades(int unidades) {
			this.unidades = unidades;
		}

		public String getNombrecliente() {
			return nombrecliente;
		}

		public void setNombrecliente(String nombrecliente) {
			this.nombrecliente = nombrecliente;
		}

		public String getFecha() {
			return fecha;
		}

		public void setFecha(String fecha) {
			this.fecha = fecha;
		}
	}
}
