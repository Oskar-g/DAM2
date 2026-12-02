package ejercicio1;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.text.DecimalFormat;

public class Productos {

	private static final File FICHERO = new File("Productos.dat");

	// Formato para mostrar los precios con 2 decimales
	private static final DecimalFormat DF = new DecimalFormat("#0.00");

	// campo identificativo, debe ser de 1 a 99 (int = 4 bytes)
	private static final short BYTES_CODIGO = 4;
	// nombre de producto (30 bytes -> 15 caracteres * 2bytes cada uno si es writeChars ) se graba sin writeUTF
	private static final short BYTES_NOMBRE = 30;
	// existencias del producto (int = 4 bytes)
	private static final short BYTES_EXISTENCIA = 4;
	// (double = 8 bytes)
	private static final short BYTES_PVP = 8;

	private static final int BYTES_REGISTRO = BYTES_CODIGO + BYTES_NOMBRE + BYTES_EXISTENCIA + BYTES_PVP;
	private static final String PLANTILLA_REGISTRO = "%10s  %-20s  %11s  %10s";

	/**
	 * Sirve para leer y mostrar los registros del fichero aleatorio de productos.
	 */
	public static void listar() {
		// si el fichero existe para proceder a su lectura o gestión se sale
		if (!FICHERO.exists()) {
			System.out.println("El fichero Productos.dat no está en la raiz del proyecto.");
			return;
		}

		/*
		 * Fichero aleatorio con datos de productos, cada registro representa un producto y no existen productos con el
		 * mismo código
		 * 
		 */
		try (RandomAccessFile file = new RandomAccessFile(FICHERO, "r")) {
			long numRegistros = calcularNumRegistros(file);

			imprimirRegistro("CODIGO", "NOMBRE", "EXISTENCIAS", "PVP");
			imprimirRegistro("----------", "--------------------", "-----------", "----------");

			for (int i = 0; i < numRegistros; i++) {
				file.seek((long) i * BYTES_REGISTRO);
				int codigoProducto = file.readInt();

				// Si el código no es válido (1 a 99 se sale)
				if (!esCodigoValido(codigoProducto)) {
					continue;
				}

				char[] cadenaChars = new char[15];
				for (int j = 0; j < cadenaChars.length; j++) {
					cadenaChars[j] = file.readChar();
				}
				String nombrePro = new String(cadenaChars).trim();

				int existencias = file.readInt();
				double pvp = file.readDouble();
				String pvpFormateado = DF.format(pvp).replace('.', ',');

				imprimirRegistro(codigoProducto, nombrePro, existencias, pvpFormateado);
			}

		} catch (Exception e) {
			System.out.println("Error al leer el fichero de productos: " + e.getMessage());
		}
	}

	/**
	 * Actualizar las existencias de un producto restándole las unidades vendidas.
	 * 
	 * @int codigoProducto
	 * @int unidadesVendidas
	 */
	public static void actualizarExistenciasProducto(int codigoProducto, int unidadesVendidas) {
		// Si el código es válido (1 a 99 y no es un registro vacío/borrado)
		if (!esCodigoValido(codigoProducto)) {
			return;
		}

		try (RandomAccessFile ficheroProductos = new RandomAccessFile(FICHERO, "rw")) {
			// Acceso directo: el código del producto determina su posición en el fichero
			long posicionRegistro = (long) (codigoProducto - 1) * BYTES_REGISTRO;

			// ## CORRECCION ## sin bucle y saltando directamente al puntero

			// Si la posición queda fuera del fichero, el producto no existe
			if (posicionRegistro >= ficheroProductos.length()) {
				System.out.println("No existe el producto con código " + codigoProducto);
				return;
			}

			// Saltamos directamente al registro y comprobamos que no es un hueco vacío
			ficheroProductos.seek(posicionRegistro);
			int codigoPro = ficheroProductos.readInt();
			if (codigoPro != codigoProducto) {
				System.out.println("No existe el producto con código " + codigoProducto);
				return;
			}

			aplicarActualizacion(unidadesVendidas, ficheroProductos, posicionRegistro);
		} catch (Exception e) {
			System.out.println("Error al actualizar el producto con código " + codigoProducto + ": " + e.getMessage());
		}
	}

	/**
	 * busca en el fichero productos un registro y le resta las unidades vendidas
	 * 
	 * @int unidadesVendidas
	 * @param ficheroProductos
	 * 
	 * @param posicionRegistro
	 *            posición donde se encuentra el registro
	 * @throws IOException
	 */
	private static void aplicarActualizacion(int unidadesVendidas, RandomAccessFile ficheroProductos,
			long posicionRegistro) throws IOException {
		// Vamos a la posición del registro y saltamos codigo y nombre para posicionar el puntero en existencias
		ficheroProductos.seek(posicionRegistro);
		ficheroProductos.skipBytes(BYTES_CODIGO);
		ficheroProductos.skipBytes(BYTES_NOMBRE);

		// leer las existencias y restar las vendidas
		int nuevasExistencias = ficheroProductos.readInt() - unidadesVendidas;

		// Vuelta a la posición original del registro para escribir el nuevo valor en existencias
		ficheroProductos.seek(posicionRegistro);
		ficheroProductos.skipBytes(BYTES_CODIGO);
		ficheroProductos.skipBytes(BYTES_NOMBRE);

		ficheroProductos.writeInt(nuevasExistencias);
	}

	// el codigo tiene que ser un valor entre 1 y 99
	private static boolean esCodigoValido(int codigoPro) {
		return codigoPro > 0 && codigoPro < 100;
	}

	private static void imprimirRegistro(Object codigoPro, Object nombrePro, Object existencias, Object pvpFormateado) {
		System.out.println(String.format(PLANTILLA_REGISTRO, codigoPro, nombrePro, existencias, pvpFormateado));
	}

	private static long calcularNumRegistros(RandomAccessFile file) throws IOException {
		return file.length() / BYTES_REGISTRO;
	}
}