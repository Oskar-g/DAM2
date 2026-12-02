package ejercicio1;

import java.io.DataInputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class Ventas {

	private static final File FICHERO = new File("DatosdeVentas.dat");

	// campo identificativo, debe ser de 1 a 99 (int = 4 bytes)
	private static final int BYTES_CODIGO = 4;
	// unidades vendidas del producto (int = 4 bytes)
	private static final int BYTES_UNIVEN = 4;
	// fecha (10 bytes)
	private static final int BYTES_FECHA = 20;

	private static final int BYTES_REGISTRO = BYTES_CODIGO + BYTES_UNIVEN + BYTES_FECHA;
	private static final String PLANTILLA_REGISTRO = "%8s  %7s  %10s";

	/**
	 * listar los datos del fichero de ventas.
	 */
	public static void listar() {
		if (!FICHERO.exists()) {
			System.out.println("El fichero de ventas no está en la raíz del proyecto.");
			return;
		}

		/*
		 * Fichero que contiene las ventas de los artículos. La información de este fichero está grabada de manera
		 * secuencial y el registro es de longitud fija. La cadena se ha grabado sin utilizar writeUTF.
		 */
		try (DataInputStream file = new DataInputStream(new FileInputStream(FICHERO))) {

			imprimirRegistro("Codigo", "UNI VEN", "FECHA");

			imprimirRegistro("--------", "-------", "----------");

			while (file.available() >= BYTES_REGISTRO) {
				try {
					int codigoPro = file.readInt();
					int uniVen = file.readInt();

					// Lectura de la fecha (10 caracteres)
					char[] fechaChars = new char[10];
					for (int j = 0; j < 10; j++) {
						fechaChars[j] = file.readChar();
					}
					String fecha = new String(fechaChars).trim();

					imprimirRegistro(codigoPro, uniVen, fecha);

				} catch (EOFException e) {
					// Fin del fichero
					break;
				}
			}

		} catch (IOException e) {
			System.out.println("Error al leer el fichero de ventas: " + e.getMessage());
		}
	}

	public static void actualizar() {
		if (!FICHERO.exists()) {
			System.out.println("El fichero de ventas no se encuentra en la raíz del proyecto.");
			return;
		}

		try (DataInputStream ficheroVentas = new DataInputStream(new FileInputStream(FICHERO))) {

			while (ficheroVentas.available() >= BYTES_REGISTRO) {
				try {
					int codigoPro = ficheroVentas.readInt();
					int uniVen = ficheroVentas.readInt();

					// skipeo la fecha porque no la uso
					ficheroVentas.skipBytes(BYTES_FECHA);

					Productos.actualizarExistenciasProducto(codigoPro, uniVen);

				} catch (EOFException e) {
					// Fin del fichero
					break;
				}
			}

			System.out.println("Existencias actualizadas");

		} catch (IOException e) {
			System.out.println("Error al procesar el fichero de ventas para la actualización: " + e.getMessage());
		}
	}

	private static void imprimirRegistro(Object codigoPro, Object uniVen, Object fecha) {
		System.out.println(String.format(PLANTILLA_REGISTRO, codigoPro, uniVen, fecha));
	}

}
