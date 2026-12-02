package ejercicio2;

import java.io.File;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;

import ejercicio2.VentasArticulos.Artic;
import ejercicio2.VentasArticulos.Articulo;
import ejercicio2.VentasArticulos.Venta;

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
			// ## CORRECCION ## Creamos el contexto JAXB a partir de la clase raíz y convertimos el XML en objetos Java con unmarshal
			JAXBContext contexto = JAXBContext.newInstance(VentasArticulos.class);
			Unmarshaller unmarshaller = contexto.createUnmarshaller();
			VentasArticulos datos = (VentasArticulos) unmarshaller.unmarshal(FICHERO);

			List<Articulo> listaArticulos = datos.getArticulos();

			System.out.println("Número de artículos: " + listaArticulos.size());

			// Recorremos cada artículo
			for (Articulo articulo : listaArticulos) {
				Artic artic = articulo.getArtic();
				double pvp = artic.getPrecio();

				// CABECERA DEL ARTICULO
				System.out.println();
				System.out.println(String.format("Código: %-12s Nombre: %s      PVP: %s", artic.getCodigo(),
						artic.getDenominacion(), DF.format(pvp)));

				imprimirRegistro("NUM VENTA", "FECHA VENTA", "NOM-CLIENTE", "UNIDADES", "IMPORTE");
				imprimirSeparador();

				int totalUnidadesArticulo = 0;
				double totalImporteArticulo = 0.0;

				// recorriendo las ventas y mostrando los registros
				for (Venta venta : articulo.getVentas()) {
					double importe = venta.getUnidades() * pvp;
					totalUnidadesArticulo += venta.getUnidades();
					totalImporteArticulo += importe;

					imprimirRegistro(venta.getNumventa(), venta.getFecha(), venta.getNombrecliente(),
							venta.getUnidades(), DF.format(importe));
				}

				// Pie de registro
				imprimirSeparador();
				imprimirRegistro("TOTALES", "", "", totalUnidadesArticulo, DF.format(totalImporteArticulo));
			}

		} catch (JAXBException e) {
			System.out.println("Error al procesar el fichero XML con JAXB: " + e.getMessage());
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
}
