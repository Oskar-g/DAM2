package ejercicio1;

import java.util.Scanner;

public class Ejercicio1 {

	public static void main(String[] args) {
		Scanner scanner = new Scanner(System.in);
		int opcion = 0;

		do {
			opcion = 0;
			mostrarMenu();
			if (scanner.hasNextInt()) {
				opcion = scanner.nextInt();
			} else {
				scanner.next();
			}
			System.out.println();

			switch (opcion) {
				case 1 :
					Productos.listar();
					break;
				case 2 :
					Ventas.listar();
					break;
				case 3 :
					Ventas.actualizar();
					break;
				case 4 :
					System.out.println("Saliendo...");
					break;
				default :
					System.out.println("Opción no válida.");
			}
			System.out.println();
		} while (opcion != 4);

		scanner.close();
	}

	/**
	 * Muestra el menú principal
	 */
	public static void mostrarMenu() {
		System.out.println("--------------------------------------------------");
		System.out.println("OPERACIONES CON PRODUCTOS realizado por Óscar Gómez");
		System.out.println("Opción 1: Listar productos");
		System.out.println("Opción 2: Listar datos ventas");
		System.out.println("Opción 3: Actualizar existencias");
		System.out.println("Opción 4: Salir");
		System.out.println("--------------------------------------------------");
	}
}
