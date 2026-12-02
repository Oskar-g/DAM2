package jardineria;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Jardineria {

	// Datos de conexión: Oracle XE 21c (Docker), servicio de la base de datos
	// conectable XEPDB1
	private static final String URL = "jdbc:oracle:thin:@//localhost:1521/XEPDB1";
	private static final String USUARIO = "JARDINERIA";
	private static final String CLAVE = "1234";

	private static final String SEPARADOR = "------------------------------------------------------";

	// Conexión compartida por todos los métodos durante la ejecución del programa
	private static Connection conexion;

	// Pojo de empleado
	public static record Empleado(int codigo, String nombre, String apellido1, String apellido2, String extension,
			String email, String codigoOficina, Integer codigoJefe, String puesto) {
	}

	// ======================================================================
	// CONEXIÓN
	// ======================================================================

	// Abre la conexión con Oracle; devuelve false si no se ha podido conectar
	public static boolean conectar() {
		try {
			// Cargamos el driver JDBC Thin de Oracle y abrimos la conexión
			Class.forName("oracle.jdbc.driver.OracleDriver");
			conexion = DriverManager.getConnection(URL, USUARIO, CLAVE);
			return true;
		} catch (ClassNotFoundException e) {
			System.out.println("No se ha podido cargar el driver de base de datos.");
		} catch (SQLException e) {
			System.out.println("No se ha podido conectar con la base de datos.");
			mostrarErrorSQL(e);
		}
		return false;
	}

	// Cierra la conexión con la base de datos
	public static void desconectar() {
		try {
			if (conexion != null && !conexion.isClosed()) {
				conexion.close();
			}
		} catch (SQLException e) {
			mostrarErrorSQL(e);
		}
	}

	// ======================================================================
	// OPCIÓN 1: INSERTAR EMPLEADO
	// ======================================================================

	public static void insertarempleado(String nombre, String apellido1, String apellido2, String extension,
			String email, String codigoOficina, Integer codigoJefe, String puesto) {
		try {
			// Antes de insertar comprobamos que la oficina y el jefe existen, acumulando
			// todos los errores
			List<String> errores = new ArrayList<>();
			if (!existeOficina(codigoOficina)) {
				errores.add("La oficina " + codigoOficina + " no existe.");
			}
			if (codigoJefe != null && !existeEmpleado(codigoJefe)) {
				errores.add("El jefe " + codigoJefe + " no existe.");
			}

			if (!errores.isEmpty()) {
				System.out.println("** ERROR. No se puede insertar:");
				errores.forEach(error -> System.out.println("   - " + error));
			} else {
				// El código del nuevo empleado es el máximo actual más uno
				int codigo = siguienteCodigoEmpleado();
				insertarEnEmpleados(new Empleado(codigo, nombre, apellido1, apellido2, extension, email, codigoOficina,
						codigoJefe, puesto));
				System.out.println("** Empleado " + nombre + " insertado con el código " + codigo);
			}
		} catch (SQLException e) {
			System.out.println("** ERROR. Empleado " + nombre + " no insertado.");
			mostrarErrorSQL(e);
		}
		System.out.println(SEPARADOR);
	}

	// ======================================================================
	// OPCIÓN 2: VISUALIZAR PEDIDOS DE UN CLIENTE
	// ======================================================================

	public static void verpedidoscliente(int codigoCliente) {
		// Datos del cliente y número de pedidos
		String sqlCliente = """
				SELECT c.nombrecliente,
				       c.lineadireccion1,
				       (SELECT COUNT(*)
				          FROM pedidos p
				         WHERE p.codigocliente = c.codigocliente) AS numpedidos
				  FROM clientes c
				 WHERE c.codigocliente = ?
				""";
		// Pedidos del cliente
		String sqlPedidos = """
				SELECT codigopedido, fechapedido, estado
				  FROM pedidos
				 WHERE codigocliente = ?
				 ORDER BY codigopedido
				""";
		// Líneas de un pedido con el nombre del producto, ordenadas por número de línea
		String sqlLineas = """
				SELECT d.numerolinea, d.codigoproducto, p.nombre, d.cantidad, d.preciounidad
				  FROM detallepedidos d
				  JOIN productos p ON p.codigoproducto = d.codigoproducto
				 WHERE d.codigopedido = ?
				 ORDER BY d.numerolinea, d.codigoproducto
				""";

		System.out.println(SEPARADOR);
		try (PreparedStatement psCliente = conexion.prepareStatement(sqlCliente)) {
			psCliente.setInt(1, codigoCliente);

			try (ResultSet rsCliente = psCliente.executeQuery()) {
				// Si la consulta no devuelve filas, el cliente no existe
				if (!rsCliente.next()) {
					System.out.println("Codigo de cliente no existe: " + codigoCliente);
					System.out.println(SEPARADOR);
					return;
				}

				// Cabecera con los datos del cliente
				int numPedidos = rsCliente.getInt("numpedidos");
				System.out.printf("COD-CLIENTE: %-12s NOMBRE: %s%n", codigoCliente + ".",
						rsCliente.getString("nombrecliente"));
				System.out.printf("DIRECCIÓN1: %s.     Número de pedidos: %d%n", rsCliente.getString("lineadireccion1"),
						numPedidos);
				System.out.println(SEPARADOR);

				if (numPedidos == 0) {
					System.out.println("El cliente no tiene pedidos.");
					System.out.println(SEPARADOR);
					return;
				}
			}

			// Variables para calcular el pedido de mayor importe y el producto más comprado
			int codigoPedidoMax = 0;
			String fechaPedidoMax = "";
			double importeMax = -1;
			Map<String, Integer> cantidadPorProducto = new LinkedHashMap<>();
			Map<String, String> nombrePorProducto = new LinkedHashMap<>();

			try (PreparedStatement psPedidos = conexion.prepareStatement(sqlPedidos);
					PreparedStatement psLineas = conexion.prepareStatement(sqlLineas)) {
				psPedidos.setInt(1, codigoCliente);

				try (ResultSet rsPedidos = psPedidos.executeQuery()) {
					// Recorremos cada pedido del cliente
					while (rsPedidos.next()) {
						int codigoPedido = rsPedidos.getInt("codigopedido");
						String fechaPedido = rsPedidos.getDate("fechapedido").toString();

						System.out.printf("  COD-PEDIDO: %d  FECHA PEDIDO: %s  ESTADO DEL PEDIDO: %s%n", codigoPedido,
								fechaPedido, rsPedidos.getString("estado"));
						imprimirLinea("NUM-LINEA", "COD-PROD", "NOMBRE PRODUCTO", "CANTIDAD", "PREC-UNID", "IMPORTE");
						imprimirSeparadorLineas();

						// Totales del pedido actual
						int totalCantidad = 0;
						double totalPrecio = 0;
						double totalImporte = 0;

						// Reutilizamos la misma sentencia preparada para las líneas de cada pedido
						psLineas.setInt(1, codigoPedido);
						try (ResultSet rsLineas = psLineas.executeQuery()) {
							while (rsLineas.next()) {
								String codigoProducto = rsLineas.getString("codigoproducto");
								int cantidad = rsLineas.getInt("cantidad");
								double precioUnidad = rsLineas.getDouble("preciounidad");
								double importe = cantidad * precioUnidad; // IMPORTE = CANTIDAD * PRECIOUNIDAD

								imprimirLinea(rsLineas.getInt("numerolinea"), codigoProducto,
										rsLineas.getString("nombre"), cantidad, formatear(precioUnidad),
										formatear(importe));

								totalCantidad += cantidad;
								totalPrecio += precioUnidad;
								totalImporte += importe;

								// Acumulamos las unidades compradas de cada producto
								cantidadPorProducto.merge(codigoProducto, cantidad, Integer::sum);
								nombrePorProducto.putIfAbsent(codigoProducto, rsLineas.getString("nombre"));
							}
						}

						// Pie del pedido con sus totales
						imprimirSeparadorLineas();
						imprimirLinea("", "", "TOTALES POR PEDIDO", totalCantidad, formatear(totalPrecio),
								formatear(totalImporte));
						System.out.println();

						// Guardamos el pedido si es el de mayor importe hasta ahora
						if (totalImporte > importeMax) {
							importeMax = totalImporte;
							codigoPedidoMax = codigoPedido;
							fechaPedidoMax = fechaPedido;
						}
					}
				}
			}

			// Buscamos el producto con más unidades compradas
			String productoMax = null;
			int cantidadMax = -1;
			for (Map.Entry<String, Integer> entrada : cantidadPorProducto.entrySet()) {
				if (entrada.getValue() > cantidadMax) {
					cantidadMax = entrada.getValue();
					productoMax = entrada.getKey();
				}
			}

			// Resumen final del cliente
			System.out.printf("COD de PEDIDO y FECHA PEDIDO CON TOTAL IMPORTE MÁXIMO: %d, %s%n", codigoPedidoMax,
					fechaPedidoMax);
			if (productoMax != null) {
				System.out.printf("COD PRODUCTO y NOMBRE PRODUCTO, del producto más comprado: %s, %s%n", productoMax,
						nombrePorProducto.get(productoMax));
			}
		} catch (SQLException e) {
			mostrarErrorSQL(e);
		}
		System.out.println(SEPARADOR);
	}

	// ======================================================================
	// OPCIÓN 3: CREAR CLIENTES SIN PEDIDO
	// ======================================================================

	public static void crearclientessinpedido() {
		System.out.println(SEPARADOR);
		try (Statement sentencia = conexion.createStatement()) {

			// 1. Crear la tabla solo si no existe
			if (!existeTabla("CLIENTESSINPEDIDO")) {
				// Copia la estructura de CLIENTES sin filas (WHERE 1 = 0); las filas se mueven
				// después
				sentencia.executeUpdate("""
						CREATE TABLE CLIENTESSINPEDIDO AS
						SELECT * FROM clientes WHERE 1 = 0
						""");
				System.out.println("Tabla CLIENTESSINPEDIDO creada.");
				sentencia.executeUpdate("""
						ALTER TABLE CLIENTESSINPEDIDO
						  ADD CONSTRAINT clientessinpedido_pk PRIMARY KEY (codigocliente)
						""");
				System.out.println("Añadida la PK en CLIENTESSINPEDIDO");
			} else {
				System.out.println("Tabla CLIENTESSINPEDIDO ya creada.");
			}

			// 3. Mover los clientes sin pedidos dentro de una transacción: o se copian y
			// borran todos, o ninguno
			moverClientesSinPedido();
		} catch (SQLException e) {
			mostrarErrorSQL(e);
		}
		System.out.println(SEPARADOR);
	}

	// Copia a CLIENTESSINPEDIDO los clientes sin pedidos y los borra de CLIENTES en
	// una transacción
	private static void moverClientesSinPedido() throws SQLException {
		// Clientes que no tienen ningún pedido
		String sqlSeleccion = """
				SELECT c.codigocliente, c.nombrecliente
				  FROM clientes c
				 WHERE NOT EXISTS (SELECT 1 FROM pedidos p WHERE p.codigocliente = c.codigocliente)
				 ORDER BY c.codigocliente
				""";
		// Si ya estaba guardado un cliente con ese código, se sustituye por los datos
		// actuales
		String sqlBorrarCopia = "DELETE FROM clientessinpedido WHERE codigocliente = ?";
		String sqlCopiar = """
				INSERT INTO clientessinpedido
				SELECT * FROM clientes WHERE codigocliente = ?
				""";
		// Mismo criterio que sqlSeleccion, para borrar exactamente los clientes copiados
		String sqlBorrar = """
				DELETE FROM clientes c
				 WHERE NOT EXISTS (SELECT 1 FROM pedidos p WHERE p.codigocliente = c.codigocliente)
				""";

		conexion.setAutoCommit(false);
		try (Statement sentencia = conexion.createStatement();
				PreparedStatement psBorrarCopia = conexion.prepareStatement(sqlBorrarCopia);
				PreparedStatement psCopiar = conexion.prepareStatement(sqlCopiar)) {

			// Copiamos cada cliente sin pedidos mostrando cuál se inserta
			int insertados = 0;
			try (ResultSet rs = sentencia.executeQuery(sqlSeleccion)) {
				while (rs.next()) {
					int codigo = rs.getInt("codigocliente");
					psBorrarCopia.setInt(1, codigo);
					psBorrarCopia.executeUpdate();
					psCopiar.setInt(1, codigo);
					psCopiar.executeUpdate();
					insertados++;
					System.out.printf("  Insertado en CLIENTESSINPEDIDO: %d - %s%n", codigo,
							rs.getString("nombrecliente"));
				}
			}

			// Borramos de CLIENTES los mismos clientes y confirmamos la transacción
			int borrados = sentencia.executeUpdate(sqlBorrar);
			conexion.commit();

			if (insertados == 0) {
				System.out.println("No quedan clientes sin pedidos en CLIENTES, no se borra ninguno.");
			} else {
				System.out.println("Clientes sin pedido, borrados de clientes: " + borrados);
			}
		} catch (SQLException e) {
			// Ante cualquier error deshacemos la copia y el borrado
			conexion.rollback();
			System.out.println("Se deshacen los cambios: no se ha movido ningún cliente.");
			throw e;
		} finally {
			conexion.setAutoCommit(true);
		}
	}

	// ======================================================================
	// OPCIÓN 4: ACTUALIZAR CLIENTES POR EMPLEADO
	// ======================================================================

	public static void actualizarclientesporempleado() {
		System.out.println(SEPARADOR);
		try (Statement sentencia = conexion.createStatement()) {

			// Añadimos la columna solo si todavía no existe
			if (!existeColumna("EMPLEADOS", "NUMCLIENTES")) {
				sentencia.executeUpdate("ALTER TABLE empleados ADD numclientes NUMBER(6)");
				System.out.println("Columna creada.");
			} else {
				System.out.println("Atención ya existe la columna.");
			}

			// Cada empleado guarda cuántos clientes tiene como representante de ventas (0
			// si ninguno)
			int registros = sentencia.executeUpdate("""
					UPDATE empleados e
					   SET numclientes = (SELECT COUNT(*)
					                        FROM clientes c
					                       WHERE c.codigoempleadorepventas = e.codigoempleado)
					""");
			System.out.println("Columnas actualizadas, reg: " + registros);

			// Mostramos los empleados que atienden algún cliente
			System.out.println();
			System.out.printf("%8s  %-35s %11s%n", "CODIGO", "EMPLEADO", "NUMCLIENTES");
			System.out.printf("%8s  %-35s %11s%n", "--------", "-----------------------------------", "-----------");
			try (ResultSet rs = sentencia.executeQuery("""
					SELECT codigoempleado, nombre, apellido1, numclientes
					  FROM empleados
					 WHERE numclientes > 0
					 ORDER BY codigoempleado
					""")) {
				while (rs.next()) {
					System.out.printf("%8d  %-35s %11d%n", rs.getInt("codigoempleado"),
							rs.getString("nombre") + " " + rs.getString("apellido1"), rs.getInt("numclientes"));
				}
			}
		} catch (SQLException e) {
			mostrarErrorSQL(e);
		}
		System.out.println(SEPARADOR);
	}

	// ======================================================================
	// OPCIÓN 5: CREAR STOCKACTUALIZADO
	// ======================================================================

	public static void crearstockactualizado() {
		System.out.println(SEPARADOR);
		try (Statement sentencia = conexion.createStatement()) {

			// La nueva columna tiene el mismo tipo que CANTIDADENSTOCK
			if (!existeColumna("PRODUCTOS", "STOCKACTUALIZADO")) {
				String tipo = tipoColumna("PRODUCTOS", "CANTIDADENSTOCK");
				sentencia.executeUpdate("ALTER TABLE productos ADD stockactualizado " + tipo);
				System.out.println("Columna creada.");
			} else {
				System.out.println("Atención ya existe la columna.");
			}

			// STOCKACTUALIZADO = CANTIDADENSTOCK - unidades vendidas (0 si el producto no
			// se ha vendido)
			int registros = sentencia.executeUpdate("""
					UPDATE productos p
					   SET stockactualizado = cantidadenstock - (SELECT NVL(SUM(d.cantidad), 0)
					                                               FROM detallepedidos d
					                                              WHERE d.codigoproducto = p.codigoproducto)
					""");
			System.out.println("Columnas actualizadas, reg: " + registros);

			// Productos que hay que reponer: stock actualizado menor de 5
			System.out.printf("%15s %15s %16s%n", "COD PRODUCTO", "CANTIDADENSTOCK", "STOCKACTUALIZADO");
			System.out.printf("%15s %15s %16s%n", "---------------", "---------------", "----------------");
			try (ResultSet rs = sentencia.executeQuery("""
					SELECT codigoproducto, cantidadenstock, stockactualizado
					  FROM productos
					 WHERE stockactualizado < 5
					 ORDER BY codigoproducto
					""")) {
				while (rs.next()) {
					System.out.printf("%15s %15d %16d%n", rs.getString("codigoproducto"), rs.getInt("cantidadenstock"),
							rs.getInt("stockactualizado"));
				}
			}
		} catch (SQLException e) {
			mostrarErrorSQL(e);
		}
		System.out.println(SEPARADOR);
	}

	// ======================================================================
	// OPCIÓN 6: OFICINAS CON FUNCIÓN ALMACENADA
	// ======================================================================

	private static final String FORMATO_OFICINAS = "%-12s %-24s %-24s %-24s %-24s %10s%n";

	// Cabecera de la tabla de oficinas (se muestra una vez antes de las llamadas)
	public static void cabeceraoficinas() {
		System.out.printf(FORMATO_OFICINAS, "COD OFICINA", "CIUDAD", "PAIS", "REGION", "DIRECCION1", "NUM EMPLES");
		System.out.printf(FORMATO_OFICINAS, "------------", "------------------------", "------------------------",
				"------------------------", "------------------------", "----------");
	}

	public static void ejeciciooficinas(String codigoOficina) {
		// Llamada a la función: el primer ? es el valor devuelto, después 1 parámetro
		// IN y 4 OUT
		String sql = "{ ? = call veroficina(?, ?, ?, ?, ?) }";

		try (CallableStatement llamada = conexion.prepareCall(sql)) {
			// Registramos el valor devuelto (número de empleados)
			llamada.registerOutParameter(1, Types.INTEGER);
			// Parámetro de entrada: código de oficina
			llamada.setString(2, codigoOficina);
			// Parámetros de salida: ciudad, país, región y dirección
			llamada.registerOutParameter(3, Types.VARCHAR);
			llamada.registerOutParameter(4, Types.VARCHAR);
			llamada.registerOutParameter(5, Types.VARCHAR);
			llamada.registerOutParameter(6, Types.VARCHAR);

			// Ejecutamos la función y mostramos lo que devuelve
			llamada.execute();
			System.out.printf(FORMATO_OFICINAS, codigoOficina, llamada.getString(3), llamada.getString(4),
					llamada.getString(5), llamada.getString(6), llamada.getInt(1));
		} catch (SQLException e) {
			System.out.println("Error al consultar la oficina " + codigoOficina);
			mostrarErrorSQL(e);
		}
	}

	// ======================================================================
	// OPCIÓN 7: TRATAR NUEVOS EMPLEADOS
	// ======================================================================

	public static void tratarnuevosempleados() {
		String sql = """
				SELECT codigoempleado, nombre, apellido1, apellido2, extension, email,
				       codigooficina, codigojefe, puesto
				  FROM nuevosempleados
				""";

		// Primero leemos todos los registros de NUEVOSEMPLEADOS
		List<Empleado> nuevos = new ArrayList<>();
		try (Statement sentencia = conexion.createStatement(); ResultSet rs = sentencia.executeQuery(sql)) {
			while (rs.next()) {
				nuevos.add(leerEmpleado(rs));
			}
		} catch (SQLException e) {
			System.out.println("No se puede leer la tabla NUEVOSEMPLEADOS.");
			mostrarErrorSQL(e);
			return;
		}

		// Después tratamos cada registro: actualizar si el empleado existe, insertar si no
		for (Empleado nuevo : nuevos) {
			try {
				Empleado actual = buscarEmpleado(nuevo.codigo());
				List<String> errores = validarOficinaYJefe(nuevo);

				if (actual == null) {
					tratarInsercion(nuevo, errores);
				} else {
					tratarActualizacion(actual, nuevo, errores);
				}
			} catch (SQLException e) {
				System.out.println("Error al tratar el empleado " + nuevo.codigo());
				mostrarErrorSQL(e);
			}
		}
	}

	// Inserta un empleado nuevo si no hay errores en sus datos
	private static void tratarInsercion(Empleado nuevo, List<String> errores) throws SQLException {
		if (!errores.isEmpty()) {
			System.out.println("Error, no inserta el empleado: " + nuevo.codigo() + ". Errores:");
			errores.forEach(error -> System.out.println("\t" + error));
			return;
		}
		insertarEnEmpleados(nuevo);
		System.out.println("* Empleado nuevo insertado " + nuevo.codigo());
	}

	// Actualiza un empleado existente si no hay errores y algún dato ha cambiado
	private static void tratarActualizacion(Empleado actual, Empleado nuevo, List<String> errores) throws SQLException {
		if (!errores.isEmpty()) {
			System.out.println("* Error, no se actualiza el empleado: " + nuevo.codigo() + ". Errores:");
			errores.forEach(error -> System.out.println("\t" + error));
			return;
		}

		// Comparamos campo a campo los datos guardados con los nuevos
		List<String> cambios = new ArrayList<>();
		anotarCambio(cambios, "nombre", actual.nombre(), nuevo.nombre());
		anotarCambio(cambios, "apellido1", actual.apellido1(), nuevo.apellido1());
		anotarCambio(cambios, "apellido2", actual.apellido2(), nuevo.apellido2());
		anotarCambio(cambios, "extension", actual.extension(), nuevo.extension());
		anotarCambio(cambios, "email", actual.email(), nuevo.email());
		anotarCambio(cambios, "codigooficina", actual.codigoOficina(), nuevo.codigoOficina());
		anotarCambio(cambios, "codigojefe", actual.codigoJefe(), nuevo.codigoJefe());
		anotarCambio(cambios, "puesto", actual.puesto(), nuevo.puesto());

		if (cambios.isEmpty()) {
			System.out.println("* No se actualiza el empleado: " + nuevo.codigo() + ". Sin cambios.");
			return;
		}

		// Actualizamos todos los campos con los valores de NUEVOSEMPLEADOS
		String sql = """
				UPDATE empleados
				   SET nombre = ?, apellido1 = ?, apellido2 = ?, extension = ?, email = ?,
				       codigooficina = ?, codigojefe = ?, puesto = ?
				 WHERE codigoempleado = ?
				""";
		try (PreparedStatement ps = conexion.prepareStatement(sql)) {
			asignarDatosEmpleado(ps, nuevo, 1);
			ps.setInt(9, nuevo.codigo());
			ps.executeUpdate();
		}

		System.out.println("* Empleado actualizado: " + nuevo.codigo() + ". Cambios:");
		cambios.forEach(cambio -> System.out.println("\t" + cambio));
	}

	// Si el valor ha cambiado, añade a la lista una descripción del cambio
	private static void anotarCambio(List<String> cambios, String campo, Object anterior, Object nuevo) {
		if (!Objects.equals(anterior, nuevo)) {
			cambios.add("Se actualiza el " + campo);
		}
	}

	// Comprueba que la oficina y el jefe del empleado existen en sus tablas
	private static List<String> validarOficinaYJefe(Empleado empleado) throws SQLException {
		List<String> errores = new ArrayList<>();
		if (!existeOficina(empleado.codigoOficina())) {
			errores.add("LA OFICINA NO EXISTE: " + empleado.codigoOficina());
		}
		if (empleado.codigoJefe() != null && !existeEmpleado(empleado.codigoJefe())) {
			errores.add("EL JEFE NO EXISTE: " + empleado.codigoJefe());
		}
		return errores;
	}

	// ======================================================================
	// MÉTODOS AUXILIARES DE EMPLEADOS
	// ======================================================================

	// Inserta un empleado en la tabla EMPLEADOS
	private static void insertarEnEmpleados(Empleado empleado) throws SQLException {
		String sql = """
				INSERT INTO empleados (codigoempleado, nombre, apellido1, apellido2, extension, email,
				                       codigooficina, codigojefe, puesto)
				VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
				""";
		try (PreparedStatement ps = conexion.prepareStatement(sql)) {
			ps.setInt(1, empleado.codigo());
			asignarDatosEmpleado(ps, empleado, 2);
			ps.executeUpdate();
		}
	}

	// Asigna los 8 datos del empleado (sin el código) a partir de la posición
	// indicada
	private static void asignarDatosEmpleado(PreparedStatement ps, Empleado empleado, int posicion)
			throws SQLException {
		ps.setString(posicion, empleado.nombre());
		ps.setString(posicion + 1, empleado.apellido1());
		ps.setString(posicion + 2, empleado.apellido2());
		ps.setString(posicion + 3, empleado.extension());
		ps.setString(posicion + 4, empleado.email());
		ps.setString(posicion + 5, empleado.codigoOficina());
		// El jefe puede ser nulo, en ese caso se indica el tipo con setNull
		if (empleado.codigoJefe() == null) {
			ps.setNull(posicion + 6, Types.INTEGER);
		} else {
			ps.setInt(posicion + 6, empleado.codigoJefe());
		}
		ps.setString(posicion + 7, empleado.puesto());
	}

	// Devuelve el empleado con ese código, o null si no existe
	private static Empleado buscarEmpleado(int codigo) throws SQLException {
		String sql = """
				SELECT codigoempleado, nombre, apellido1, apellido2, extension, email,
				       codigooficina, codigojefe, puesto
				  FROM empleados
				 WHERE codigoempleado = ?
				""";
		try (PreparedStatement ps = conexion.prepareStatement(sql)) {
			ps.setInt(1, codigo);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? leerEmpleado(rs) : null;
			}
		}
	}

	// Construye un Empleado con la fila actual del ResultSet
	private static Empleado leerEmpleado(ResultSet rs) throws SQLException {
		int codigoJefe = rs.getInt("codigojefe");
		// getInt devuelve 0 si la columna es NULL; con wasNull distinguimos el caso
		Integer jefe = rs.wasNull() ? null : codigoJefe;
		return new Empleado(rs.getInt("codigoempleado"), rs.getString("nombre"), rs.getString("apellido1"),
				rs.getString("apellido2"), rs.getString("extension"), rs.getString("email"),
				rs.getString("codigooficina"), jefe, rs.getString("puesto"));
	}

	// Calcula el siguiente código de empleado: máximo actual + 1
	private static int siguienteCodigoEmpleado() throws SQLException {
		try (Statement sentencia = conexion.createStatement();
				ResultSet rs = sentencia.executeQuery("SELECT NVL(MAX(codigoempleado), 0) + 1 FROM empleados")) {
			rs.next();
			return rs.getInt(1);
		}
	}

	// Ejecuta una consulta con un parámetro y devuelve true si hay al menos 1
	// registro
	private static boolean existeRegistro(String sql, Object valor) throws SQLException {
		try (PreparedStatement ps = conexion.prepareStatement(sql)) {
			ps.setObject(1, valor);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() && rs.getInt(1) > 0;
			}
		}
	}

	private static boolean existeEmpleado(int codigo) throws SQLException {
		return existeRegistro("SELECT COUNT(*) FROM empleados WHERE codigoempleado = ?", codigo);
	}

	private static boolean existeOficina(String codigo) throws SQLException {
		return existeRegistro("SELECT COUNT(*) FROM oficinas WHERE codigooficina = ?", codigo);
	}

	// ======================================================================
	// METADATOS (DatabaseMetaData)
	// ======================================================================

	// Comprueba si existe una tabla en el esquema
	private static boolean existeTabla(String tabla) throws SQLException {
		DatabaseMetaData dbmd = conexion.getMetaData();
		try (ResultSet rs = dbmd.getTables(null, USUARIO, tabla, new String[] { "TABLE" })) {
			return rs.next();
		}
	}

	// Comprueba si existe una columna en una tabla
	private static boolean existeColumna(String tabla, String columna) throws SQLException {
		DatabaseMetaData dbmd = conexion.getMetaData();
		try (ResultSet rs = dbmd.getColumns(null, USUARIO, tabla, columna)) {
			return rs.next();
		}
	}

	// Devuelve el tipo de una columna NUMBER en formato SQL
	private static String tipoColumna(String tabla, String columna) throws SQLException {
		DatabaseMetaData dbmd = conexion.getMetaData();
		try (ResultSet rs = dbmd.getColumns(null, USUARIO, tabla, columna)) {
			if (!rs.next()) {
				throw new SQLException("No existe la columna " + tabla + "." + columna);
			}
			return rs.getString("TYPE_NAME") + "(" + rs.getInt("COLUMN_SIZE") + "," + rs.getInt("DECIMAL_DIGITS") + ")";
		}
	}

	// ======================================================================
	// UTILIDADES DE SALIDA
	// ======================================================================

	private static final String FORMATO_LINEA = "    %9s  %-9s %-45s %9s %10s %10s%n";

	private static void imprimirLinea(Object numLinea, Object codProducto, Object nombre, Object cantidad,
			Object precio, Object importe) {
		System.out.printf(FORMATO_LINEA, numLinea, codProducto, nombre, cantidad, precio, importe);
	}

	private static void imprimirSeparadorLineas() {
		imprimirLinea("---------", "---------", "---------------------------------------------", "---------",
				"----------", "----------");
	}

	// Formatea un número con 2 decimales
	private static String formatear(double valor) {
		return String.format("%.2f", valor);
	}

	// Muestra el código y el mensaje de una excepción SQL
	private static void mostrarErrorSQL(SQLException e) {
		System.out.println("Código de error: " + e.getErrorCode() + "\nMensaje de error: " + e.getMessage());
	}
}
