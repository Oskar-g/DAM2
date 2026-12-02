package jardineria;

import java.util.Scanner;

public class Main {

	public static void main(String[] args) {
		// Abrimos una única conexión para toda la ejecución; si falla no tiene sentido
		// mostrar el menú
		if (!Jardineria.conectar()) {
			return;
		}

		Scanner scanner = new Scanner(System.in);
		int opcion;

		// Bucle principal: se repite el menú hasta que se pulse 0
		do {
			mostrarMenu();
			opcion = leerOpcion(scanner);

			// Cada opción llama a su método con datos de prueba fijos
			switch (opcion) {
			case 1 -> {
				Jardineria.insertarempleado("Nombre1", "apellido1", "apellido2", "Ext 1", "nombre1@correo.es", "ofi1",
						9999, "Puesto1"); // error oficina y jefe
				Jardineria.insertarempleado("María", "Pérez", "Torres", "Ext 1", "maria@correo.es", "TAL-ES", 1,
						"Puesto1"); // se inserta correctamente
			}
			case 2 -> {
				Jardineria.verpedidoscliente(2); // no existe
				Jardineria.verpedidoscliente(6); // no tiene pedidos
				Jardineria.verpedidoscliente(1); // sí tiene pedidos
			}
			case 3 -> Jardineria.crearclientessinpedido();
			case 4 -> Jardineria.actualizarclientesporempleado();
			case 5 -> Jardineria.crearstockactualizado();
			case 6 -> {
				Jardineria.cabeceraoficinas();
				Jardineria.ejeciciooficinas("BCN-ES"); // existe y tiene empleados
				Jardineria.ejeciciooficinas("GR-ES "); // oficina no existe
				Jardineria.ejeciciooficinas("BIO-ES"); // oficina existe sin empleados
			}
			case 7 -> Jardineria.tratarnuevosempleados();
			case 0 -> System.out.println("Saliendo...");
			default -> System.out.println("Opción no válida.");
			}
			System.out.println();
		} while (opcion != 0);

		// Al salir liberamos el teclado y la conexión
		scanner.close();
		Jardineria.desconectar();
	}

	// Muestra el menú principal de la aplicación
	private static void mostrarMenu() {
		System.out.println("----------------------------------------------------------");
		System.out.println(" OPERACIONES CON PRODUCTOS realizado por Óscar Gómez Aparicio");
		System.out.println("    Opción 1: Insertar Empleado.");
		System.out.println("    Opción 2: Visualizar pedidos de un cliente.");
		System.out.println("    Opción 3: Crear clientes sin pedido.");
		System.out.println("    Opción 4: Actualizar Clientes por empleado.");
		System.out.println("    Opción 5: Crear STOCKACTUALIZADO.");
		System.out.println("    Opción 6: Oficinas con función almacenada.");
		System.out.println("    Opción 7: Tratar nuevos empleados.");
		System.out.println("    Opción 0: Salir.");
		System.out.println("----------------------------------------------------------");
		System.out.println("Teclea la opción:");
	}

	// Lee la opción del teclado; si no es un número devuelve -1 (opción no válida)
	private static int leerOpcion(Scanner scanner) {
		if (scanner.hasNextInt()) {
			return scanner.nextInt();
		}
		// Descartamos lo tecleado; si no hay más entrada (fin de fichero) salimos
		if (scanner.hasNext()) {
			scanner.next();
			return -1;
		}
		return 0;
	}
}
