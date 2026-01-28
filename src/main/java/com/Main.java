package com.grupoddsi;

import java.text.SimpleDateFormat;
import java.sql.*;
import java.util.*;
import java.util.Date; ////////////////////////////////////////////////////////////////////////////////////////

public class Main {
    private static final String DB_HOST = "oracle0.ugr.es";
    private static final String DB_PORT = "1521";
    private static final String DB_NAME = "practbd";
    private static final String JDBC_URL = "jdbc:oracle:thin:@//" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME;

    private static final Scanner scanner = new Scanner(System.in);

    private static final int ERR_SECUENCIA_NO_EXISTE = 2289;
    private static final int ERR_TABLA_NO_EXISTE = 942;
    private static final String DNI_LETRAS = "TRWAGMYFPDXBNJZSQVHLCKE";
    // dni asi

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Error: Not enough arguments.");
            System.err.println("Use: mvn exec:java -Dexec.args=\"<user> <password>\"");
            System.exit(1);
        }

        String dbUser = args[0];
        String dbPass = args[1];

        System.out.println("--- Running aplication ---");

        try (Connection connection = DriverManager.getConnection(JDBC_URL, dbUser, dbPass)) {
            System.out.println("Connection to Oracle stablished as " + dbUser + "!");
            connection.setAutoCommit(false);

            System.out.println("Welcome to the Hospital Information System.");
            System.out.println("\nWARNING: Access is limited to authorized users only.");
            System.out.println("Unauthorized access may result in legal proceedings.\n");

            boolean salir = false;
            while (!salir) {
                mostrarMenu();
                int opcion = -1;
                try {
                    opcion = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.err.println("Error: Insert a valid number.");
                    continue;
                }
                switch (opcion) {
                    case 1: case 2: case 3: case 4: case 6:
                        displayPropertyDisclaimer();
                        break;
                    case 5:
                        facturacion(connection);
                        break;
                    case 7:
                        salir = cerrarSesion(connection);
                        break;
                    default:
                        System.err.println("Unvalid Option.");
                        break;
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }

        System.out.println("--- Aplication closed ---");
        System.exit(0);
    }

    private static void mostrarMenu() {
        System.out.println("Seleccione subsistema");
        System.out.println("1. Pacientes");
        System.out.println("2. Medicos");
        System.out.println("3. Recursos e infraestructura");
        System.out.println("4. Laboratorio y Pruebas");
        System.out.println("5. Facturación y Gestión de Capital");
        System.out.println("6. Medicamentos");
        System.out.println("7. Salir");
        System.out.print("-> ");
    }

    private static boolean cerrarSesion(Connection con) {
        try {
            con.commit();
            System.out.println("Cambios guardados correctamente.");
            System.out.println("Cerrando sesión...");
            return true;
        } catch (SQLException e) {
            System.err.println("Error al cerrar la sesión: " + e.getMessage());
        }

        return false;
    }
	
	public static void displayPropertyDisclaimer() {
        System.out.println("\n[NOTICE]");
        System.out.println("This module is the intellectual property of my project teammates.");
        System.out.println("To respect their work, this code has been excluded from this repository.");
        System.out.println("Please select option 5 to view the 'Subsistema de Facturación'\n.");
    }

    /////////////////////////////////////////////////////////////////////////
    // 5. FACTURACIÓN Y GESTIÓN DE CAPITAL
    /////////////////////////////////////////////////////////////////////////

    private static void facturacion(Connection connection) {
        if (!aceptarCondicionesLegales()) {
            System.out.println("Debe aceptar las condiciones legales para continuar.");
            return;
        }
        boolean salir = false;
        while (!salir) {
            System.out.println("\n=== FACTURACIÓN Y GESTIÓN DE CAPITAL ===");
            System.out.println("1. Generar factura para un paciente");
            System.out.println("2. Registrar pago de factura");
            System.out.println("3. Consultar facturas de un paciente");
            System.out.println("4. Calcular ingresos del hospital (período)");
            System.out.println("5. Calcular gastos en medicamentos (período)");
            System.out.println("6. Volver al menú principal");
            System.out.print("-> ");

            int opcion = -1;
            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.err.println("Error: Introduce un número válido.");
                continue;
            }
            switch (opcion) {
                case 1:
                    generarFactura(connection);
                    break;
                case 2:
                    registrarPagoFactura(connection);
                    break;
                case 3:
                    consultarInformacionFinanciera(connection);
                    break;
                case 4:
                    calcularIngresosHospital(connection);
                    break;
                case 5:
                    calcularGastosMedicamentos(connection);
                    break;
                case 6:
                    return;
                default:
                    System.err.println("Opción no válida.");
                    break;
            }
        }
    }

    // ---------------------------------------------
    // RF5.1: Generar factura para un paciente
	private static void generarFactura(Connection connection) {
	    System.out.println("\n--- GENERAR FACTURA (RF5.1) ---");

	    // 1. Obtener DNI del paciente
	    String dniPaciente;
	    try {
		   System.out.print("Introduzca DNI del paciente (9 caracteres): ");
		   dniPaciente = scanner.nextLine();

		   // Validaciones de formato
		   if (dniPaciente.length() != 9) {
		       System.err.println("Error: El DNI debe tener 9 caracteres.");
		       return;
		   }

		   if (!dniConLetraValida(dniPaciente)) {
		       System.err.println("Error: DNI no válido (número/letra no coinciden).");
		       return;
		   }

	    } catch (Exception e) {
		   System.err.println("Error al leer el DNI.");
		   return;
	    }

	    // 2. Obtener importe de la factura
	    System.out.print("Introduzca importe total: ");
	    double importe;
	    try {
		   importe = Double.parseDouble(scanner.nextLine());
	    } catch (NumberFormatException e) {
		   System.err.println("Error: Importe debe ser un número válido.");
		   return;
	    }

	    // Validar importe no negativo
	    if (importe < 0) {
		   System.err.println("ORA-2001: Error: RSS.2 - El importe de la factura no puede ser negativo.");
		   return;
	    }

	    System.out.print("Introduzca detalles de la factura (servicios médicos prestados): ");
	    String detalles = scanner.nextLine();

	    if (detalles == null || detalles.trim().isEmpty()) {
		   detalles = "Servicios médicos varios";
	    }

	    // 3. Generar ID
	    int idFactura = obtenerSiguienteIdFactura(connection);
	    if (idFactura == -1) {
		   System.err.println("Error al generar ID de factura.");
		   return;
	    }


	    String sql = "INSERT INTO Facturas (ID_Factura, Fecha_emision, Importe_total, Estado_pago, Detalles, DNI_Paciente) "
		          + "VALUES (?, SYSDATE, ?, 0, ?, ?)";

	    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
		   stmt.setInt(1, idFactura);
		   stmt.setDouble(2, importe);
		   stmt.setString(3, detalles);
		   stmt.setString(4, dniPaciente);

		   int rowsAffected = stmt.executeUpdate();

		   if (rowsAffected > 0) {
		       System.out.println("\n══════════════════════════════════════════");
		       System.out.println("        FACTURA GENERADA EXITOSAMENTE");
		       System.out.println("══════════════════════════════════════════");
		       System.out.println("ID Factura:      " + idFactura);
		       System.out.println("DNI Paciente:    " + dniPaciente);
		       System.out.println("Importe total:   " + String.format("%.2f", importe) + " €");
		       System.out.println("══════════════════════════════════════════");

		       connection.commit();
		   } else {
		       System.err.println("Error: No se pudo generar la factura.");
		   }
	    } catch (SQLException e) {
		   System.err.println("Error SQL: " + e.getMessage());
		   try {
		       connection.rollback();
		   } catch (SQLException rollbackEx) {
		       System.err.println("Error al hacer rollback.");
		   }
	    }
	}
	
    private static int obtenerSiguienteIdFactura(Connection connection) {
        String sql = "SELECT NVL(MAX(ID_Factura), 0) + 1 as next_id FROM Facturas";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt("next_id");
            }
        } catch (SQLException e) {
            System.err.println("Error al generar ID de factura: " + e.getMessage());
        }
        return -1;
    }

    // ---------------------------------------------
    // RF5.2: Registrar pago de factura
    private static void registrarPagoFactura(Connection connection) {
        System.out.println("\n--- REGISTRAR PAGO DE FACTURA (RF5.2) ---");

        System.out.print("Introduzca ID de la factura a pagar: ");
        int idFactura = -1;
        try {
            idFactura = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.err.println("Error: ID de factura debe ser un número.");
            return;
        }

        // Verificar que la factura existe (RSS.3)
        if (!existeFactura(connection, idFactura)) {
            System.err.println("Error: RSS.3 - La factura a pagar debe existir previamente en el sistema.");
            return;
        }

        // Verificar estado actual de la factura
        if (facturaYaPagada(connection, idFactura)) {
            System.err.println("ORA-2001: Error: La factura ya está pagada.");
            return;
        }

        // Obtener información de la factura
        double importeTotal = obtenerImporteFactura(connection, idFactura);
        System.out.println("Importe total de la factura: " + importeTotal + " €");

        // Registrar el pago
        String sql = "UPDATE Facturas SET Estado_pago = 1 WHERE ID_Factura = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idFactura);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("\n✓ Pago registrado exitosamente:");
                System.out.println("  ID Factura: " + idFactura);
                System.out.println("  Importe total: " + importeTotal + " €");
                System.out.println("  Estado: Pagada (1)");
                System.out.println("  Fecha pago: " + new java.util.Date());

                connection.commit();
            } else {
                System.err.println("Error: No se pudo registrar el pago.");
            }
        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Error al hacer rollback: " + rollbackEx.getMessage());
            }
        }
    }

    // Métodos auxiliares necesarios para RF5.2
    private static boolean existeFactura(Connection connection, int idFactura) {
        String sql = "SELECT COUNT(*) FROM Facturas WHERE ID_Factura = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idFactura);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar factura: " + e.getMessage());
        }
        return false;
    }

    private static boolean facturaYaPagada(Connection connection, int idFactura) {
        String sql = "SELECT Estado_pago FROM Facturas WHERE ID_Factura = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idFactura);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("Estado_pago") == 1;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar estado de factura: " + e.getMessage());
        }
        return false;
    }

    private static double obtenerImporteFactura(Connection connection, int idFactura) {
        String sql = "SELECT Importe_total FROM Facturas WHERE ID_Factura = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idFactura);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("Importe_total");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener importe de factura: " + e.getMessage());
        }
        return 0;
    }

    // ---------------------------------------------
    // RF5.3: Calcular ingresos del hospital
    private static void calcularIngresosHospital(Connection connection) {
        System.out.println("\n--- CALCULAR INGRESOS DEL HOSPITAL (RF5.3) ---");

        // Obtener período de análisis
        System.out.print("Introduzca fecha de inicio (YYYY-MM-DD): ");
        String fechaInicioStr = scanner.nextLine();
        System.out.print("Introduzca fecha de fin (YYYY-MM-DD): ");
        String fechaFinStr = scanner.nextLine();

        // Validar fechas (RSS.4)
        try {
            java.sql.Date fechaInicio = java.sql.Date.valueOf(fechaInicioStr);
            java.sql.Date fechaFin = java.sql.Date.valueOf(fechaFinStr);

            if (fechaInicio.after(fechaFin)) {
                System.err.println("Error: RSS.4 - La fecha de inicio debe ser menor que la fecha de fin.");
                return;
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Error: Formato de fecha incorrecto. Use YYYY-MM-DD.");
            return;
        }

        // Calcular ingresos (facturas cobradas en el período)
        String sql = "SELECT COUNT(*) as num_facturas, SUM(Importe_total) as total_ingresos " +
                "FROM Facturas " +
                "WHERE Estado_pago = 1 " +
                "AND Fecha_emision BETWEEN TO_DATE(?, 'YYYY-MM-DD') AND TO_DATE(?, 'YYYY-MM-DD')";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, fechaInicioStr);
            stmt.setString(2, fechaFinStr);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int numFacturas = rs.getInt("num_facturas");
                double totalIngresos = rs.getDouble("total_ingresos");

                if (rs.wasNull()) {
                    totalIngresos = 0;
                }

                System.out.println("\n══════════════════════════════════════════");
                System.out.println("       INFORME DE INGRESOS DEL HOSPITAL");
                System.out.println("══════════════════════════════════════════");
                System.out.println("Período:          " + fechaInicioStr + " a " + fechaFinStr);
                System.out.println("Facturas cobradas: " + numFacturas);
                System.out.println("Total ingresos:    " + String.format("%.2f", totalIngresos) + " €");
                System.out.println("══════════════════════════════════════════");
            } else {
                System.out.println("No se encontraron facturas cobradas en el período especificado.");
            }

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }

    // ---------------------------------------------
    // RF5.4: Consultar información financiera - Listar facturas de un paciente
    private static void consultarInformacionFinanciera(Connection connection) {
        System.out.println("\n--- CONSULTAR INFORMACIÓN FINANCIERA (RF5.4) ---");
        System.out.println("(Listar facturas de un paciente)");

        // Obtener DNI del paciente (RDE5.4)
        String dniPaciente;
        try {
            System.out.print("Introduzca DNI del paciente (9 caracteres): ");
            dniPaciente = scanner.nextLine();

            if (dniPaciente.length() != 9) {
                System.err.println("Error: El DNI debe tener 9 caracteres.");
                return;
            }

            if (!dniConLetraValida(dniPaciente)) {
                System.err.println("Error: DNI no válido (número/letra no coinciden).");
                return;
            }
        } catch (Exception e) {
            System.err.println("Error al leer el DNI.");
            return;
        }

        // Consultar facturas del paciente (RDR5.2)
        String sql = "SELECT ID_Factura, Fecha_emision, Importe_total, Estado_pago, Detalles " +
                "FROM Facturas " +
                "WHERE DNI_Paciente = ? " +
                "ORDER BY Fecha_emision DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, dniPaciente);
            ResultSet rs = stmt.executeQuery();

            // Mostrar informe (RDS5.4)
            System.out.println("\n══════════════════════════════════════════");
            System.out.println("       INFORME FINANCIERO DEL PACIENTE");
            System.out.println("══════════════════════════════════════════");
            System.out.println("DNI:      " + dniPaciente);
            System.out.println("Fecha consulta: " + new java.util.Date());
            System.out.println("══════════════════════════════════════════");

            System.out.println("\nLISTADO DE FACTURAS:");
            System.out.println("══════════════════════════════════════════════════════════════");
            System.out.printf("%-12s %-15s %-12s %-12s %-30s%n",
                    "ID Factura", "Fecha", "Importe (€)", "Estado", "Detalles");
            System.out.println("══════════════════════════════════════════════════════════════");

            int contador = 0;
            int contadorPagadas = 0;
            int contadorPendientes = 0;
            double totalPagadas = 0;
            double totalPendientes = 0;

            while (rs.next()) {
                contador++;
                int idFactura = rs.getInt("ID_Factura");
                Date fechaEmision = rs.getDate("Fecha_emision");
                double importeTotal = rs.getDouble("Importe_total");
                int estadoPago = rs.getInt("Estado_pago");
                String detalles = rs.getString("Detalles");

                // Limitar longitud de detalles
                String detallesCorto = detalles;
                if (detalles != null && detalles.length() > 30) {
                    detallesCorto = detalles.substring(0, 27) + "...";
                }

                String estadoTexto = (estadoPago == 1) ? "PAGADA" : "PENDIENTE";

                if (estadoPago == 1) {
                    contadorPagadas++;
                    totalPagadas += importeTotal;
                } else {
                    contadorPendientes++;
                    totalPendientes += importeTotal;
                }

                System.out.printf("%-12d %-15s %-12.2f %-12s %-30s%n",
                        idFactura,
                        fechaEmision.toString(),
                        importeTotal,
                        estadoTexto,
                        detallesCorto != null ? detallesCorto : "");
            }

            System.out.println("══════════════════════════════════════════════════════════════");

            // Mostrar resumen financiero
            System.out.println("\nRESUMEN FINANCIERO:");
            System.out.println("══════════════════════════════════════════════════════════════");

            if (contador == 0) {
                System.out.println("No se encontraron facturas para este paciente.");
            } else {
                System.out.println("Total facturas encontradas: " + contador);
                System.out.println("\n--- FACTURAS PAGADAS ---");
                System.out.println("  Cantidad:   " + contadorPagadas);
                System.out.println("  Importe:    " + String.format("%.2f", totalPagadas) + " €");

                System.out.println("\n--- FACTURAS PENDIENTES ---");
                System.out.println("  Cantidad:   " + contadorPendientes);
                System.out.println("  Importe:    " + String.format("%.2f", totalPendientes) + " €");

                System.out.println("\n--- TOTAL GENERAL ---");
                System.out.println("  Total facturas: " + contador);
                System.out.println("  Importe total:  " + String.format("%.2f", totalPagadas + totalPendientes) + " €");
                System.out.println("  Saldo pendiente: " + String.format("%.2f", totalPendientes) + " €");
            }

            System.out.println("══════════════════════════════════════════════════════════════");
        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }

    // ---------------------------------------------
    // RF5.5: Calcular gastos en medicamentos
    private static void calcularGastosMedicamentos(Connection connection) {
        System.out.println("\n--- CALCULAR GASTOS EN MEDICAMENTOS (RF5.5) ---");

        // Calcular suma total de medicamentos (Unidades_disponibles * Precio_dosis)
        String sql = "SELECT SUM(UNIDADES_DISPONIBLES * PRECIO_DOSIS) as gasto_total " +
                "FROM MEDICAMENTO";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                double gastoTotal = rs.getDouble("gasto_total");

                if (rs.wasNull()) {
                    gastoTotal = 0;
                }

                // RDS5.5: Mostrar informe con ID y gasto total
                System.out.println("\nINFORME DE GASTOS EN MEDICAMENTOS");
                System.out.println("==================================");
                System.out.println("ID Informe:   " + System.currentTimeMillis() % 10000);
                System.out.println("Gasto total:  " + String.format("%.2f", gastoTotal) + " €");
                System.out.println("==================================");

            } else {
                System.out.println("No se pudo calcular el gasto.");
            }

        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
	private static boolean dniConLetraValida(String dni) {
        if (dni == null || dni.length() != 9) {
            return false;
        }
        String numeros = dni.substring(0, 8);
        char letra = Character.toUpperCase(dni.charAt(8));
        try {
            int num = Integer.parseInt(numeros);
            return DNI_LETRAS.charAt(num % 23) == letra;
        } catch (NumberFormatException e) {
            return false;
        }
    }


    /////////////////////////////////////////////////////////////////////////
    // Avisos Legales
    /////////////////////////////////////////////////////////////////////////

    private static boolean aceptarCondicionesLegales() {
        System.out.println("\n--- AVISO LEGAL Y PROTECCIÓN DE DATOS ---");
        System.out.println("De conformidad con el RGPD y la LOPDGDD, se informa que los datos");
        System.out.println("personales y de salud recogidos serán tratados con fines médicos.");
        System.out.println("Responsable: Hospital Grupo DDSI.");
        System.out.println("Derechos: Puede ejercer sus derechos de acceso, rectificación,");
        System.out.println("supresión y oposición ante la administración del centro.");
        System.out.println("---------------------------------------------");
        System.out.print("¿Autoriza el tratamiento de sus datos? (S/N): ");

        String respuesta = scanner.nextLine().trim().toUpperCase();
        return respuesta.equals("S");
    }




}
