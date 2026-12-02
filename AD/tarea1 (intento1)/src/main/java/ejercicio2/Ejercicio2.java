package ejercicio2;

import java.io.File;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

public class Ejercicio2 {

	private static final File FICHERO = new File("ventasarticulosdos.xml");
	private static final String PLANTILLA_REGISTRO = "%-9s  %-11s  %-25s  %-9s  %-10s";

	// Formato para mostrar los precios con 1 decimal y delimitado por puntos como en USA
	private static final DecimalFormat DF = new DecimalFormat("#0.0", new DecimalFormatSymbols(Locale.US));

	public static void main(String[] args) {

		if (!FICHERO.exists()) {
			System.out.println("El fichero ventasarticulosdos.xml no se encuentra en la raíz del proyecto.");
			return;
		}

		try {
			// Mapeo directamente con los record usando jackson y me ahorro usar DocumentBuilder e ir buscando los nodos
			VentasRoot datos = new XmlMapper().readValue(FICHERO, VentasRoot.class);

			List<Articulo> listaArticulos = datos.articulos();

			System.out.println("Número de artículos: " + listaArticulos.size());

			// Recorremos cada artículo mapeado
			for (Articulo articulo : listaArticulos) {
				ArticDetalle detalle = articulo.detalle();
				String codigo = detalle.codigo();
				String denominacion = detalle.denominacion();
				double pvp = detalle.precio();

				// CABECERA DEL ARTICULO
				System.out.println();
				System.out.println(
						String.format("Código: %-12s Nombre: %s      PVP: %s", codigo, denominacion, DF.format(pvp)));

				imprimirRegistro("NUM VENTA", "FECHA VENTA", "NOM-CLIENTE", "UNIDADES", "IMPORTE");
				imprimirSeparador();

				int totalUnidadesArticulo = 0;
				double totalImporteArticulo = 0.0;

				List<Venta> ventas = articulo.ventas();

				// evitando nullpointer
				if (ventas == null) {
					continue;
				}

				// recorriendo las ventas y mostrando los registros
				for (Venta venta : articulo.ventas()) {
					double importe = venta.unidades() * pvp;
					totalUnidadesArticulo += venta.unidades();
					totalImporteArticulo += importe;

					imprimirRegistro(venta.numventa(), venta.fecha(), venta.nombrecliente(), venta.unidades(),
							DF.format(importe));
				}

				// Pie de registro
				imprimirSeparador();
				imprimirRegistro("TOTALES", "", "", totalUnidadesArticulo, DF.format(totalImporteArticulo));
			}

		} catch (Exception e) {
			System.out.println("Error al procesar el fichero XML: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private static void imprimirRegistro(Object numVenta, Object fecha, Object nombreCliente, Object unidades,
			Object importe) {
		System.out.println(String.format(PLANTILLA_REGISTRO, numVenta, fecha, nombreCliente, unidades, importe));
	}

	private static void imprimirSeparador() {
		imprimirRegistro("---------", "-----------", "-------------------------", "---------", "----------");
	}

	// ---------- Records para parseo de xml

	@JacksonXmlRootElement(localName = "ventasarticulos")
	private record VentasRoot(
			@JacksonXmlProperty(localName = "articulo") @JacksonXmlElementWrapper(useWrapping = false) List<Articulo> articulos) {
	}

	private record Articulo(@JacksonXmlProperty(localName = "artic") ArticDetalle detalle,

			@JacksonXmlProperty(localName = "ventas") List<Venta> ventas) {
	}

	private record ArticDetalle(String codigo, String denominacion, int stock, double precio) {
	}

	@JacksonXmlRootElement(localName = "venta")
	private record Venta(int numventa, int unidades, String nombrecliente, String fecha) {
	}

}