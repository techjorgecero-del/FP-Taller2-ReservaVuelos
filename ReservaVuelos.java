import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

/**
 * Sistema de reserva de vuelos (Taller 2 - Fundamentos de Programación).
 *
 * Restricciones implementadas:
 *  a) Número de asientos: cada avión tiene 10 filas x 4 asientos (40 asientos).
 *  b) Tiempo de reserva: se reserva desde 30 días antes hasta 24 horas antes de la salida.
 *  c) Ruta según el tipo de boleto: el boleto Nacional solo ofrece rutas nacionales
 *     y el boleto Internacional solo rutas internacionales.
 *  d) Equipaje: Nacional, hasta 1 maleta de 23 kg; Internacional, hasta 2 maletas de 23 kg.
 *     En ambos casos, equipaje de mano de hasta 8 kg.
 *
 * Autor: Jorge Dee Dee Delgado Maza
 */
public class ReservaVuelos {

    // ---------- a) Asientos ----------
    static final int FILAS = 10;
    static final int ASIENTOS_POR_FILA = 4;
    static final int CAPACIDAD = FILAS * ASIENTOS_POR_FILA;
    static final char[] LETRAS_ASIENTO = {'A', 'B', 'C', 'D'};

    // ---------- b) Tiempo de reserva ----------
    static final int HORAS_MINIMAS_ANTES_DE_SALIR = 24;
    static final int DIAS_MAXIMOS_DE_ANTICIPACION = 30;

    // ---------- c) Tipos de boleto ----------
    static final int NACIONAL = 1;
    static final int INTERNACIONAL = 2;

    // ---------- d) Equipaje ----------
    static final int MAX_MALETAS_NACIONAL = 1;
    static final int MAX_MALETAS_INTERNACIONAL = 2;
    static final double PESO_MAX_MALETA_KG = 23.0;
    static final double PESO_MAX_MANO_KG = 8.0;

    // ---------- Vuelos disponibles ----------
    static final String[] CODIGO_VUELO = {"EC-101", "EC-205", "EC-310", "IN-402", "IN-518", "IN-630"};
    static final String[] RUTA_VUELO = {
        "Guayaquil -> Quito", "Guayaquil -> Cuenca", "Quito -> Galápagos (Baltra)",
        "Guayaquil -> Bogotá", "Guayaquil -> Lima", "Quito -> Miami"};
    static final int[] TIPO_VUELO = {NACIONAL, NACIONAL, NACIONAL, INTERNACIONAL, INTERNACIONAL, INTERNACIONAL};
    static final double[] PRECIO_VUELO = {85.00, 95.00, 210.00, 240.00, 260.00, 420.00};
    // Horas que faltan para la salida de cada vuelo, contadas desde que se abre el programa.
    static final int[] HORAS_HASTA_SALIDA = {72, 12, 240, 96, 1000, 48};

    static LocalDateTime[] salidaVuelo = new LocalDateTime[CODIGO_VUELO.length];
    static boolean[][][] asientoOcupado = new boolean[CODIGO_VUELO.length][FILAS][ASIENTOS_POR_FILA];

    // ---------- Reservas registradas ----------
    static final int MAX_RESERVAS = CODIGO_VUELO.length * CAPACIDAD;
    static Reserva[] reservas = new Reserva[MAX_RESERVAS];
    static int totalReservas = 0;

    static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    static final Scanner teclado = new Scanner(System.in);

    /** Datos de una reserva confirmada. */
    static class Reserva {
        String codigo;
        String nombre;
        String documento;
        int edad;
        String telefono;
        String correo;
        int vuelo;
        int fila;
        int columna;
        int maletas;
        double pesoTotalMaletas;
        double pesoMano;
        double total;
    }

    public static void main(String[] args) {
        inicializarVuelos();
        mostrarBienvenida();

        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opción: ", 1, 5);
            switch (opcion) {
                case 1: mostrarVuelos(); break;
                case 2: verMapaDeAsientos(); break;
                case 3: realizarReserva(); break;
                case 4: consultarReservas(); break;
                case 5: System.out.println("\nGracias por usar el sistema. ¡Buen viaje!"); break;
            }
        } while (opcion != 5);
    }

    // =====================================================================
    //  Menú e información
    // =====================================================================

    static void inicializarVuelos() {
        LocalDateTime ahora = LocalDateTime.now().truncatedTo(ChronoUnit.HOURS);
        for (int i = 0; i < CODIGO_VUELO.length; i++) {
            salidaVuelo[i] = ahora.plusHours(HORAS_HASTA_SALIDA[i]);
        }
    }

    static void mostrarBienvenida() {
        linea();
        System.out.println("        SISTEMA DE RESERVA DE VUELOS - AEROLÍNEA ECUAVUELA");
        linea();
        System.out.println("Fecha y hora actual: " + LocalDateTime.now().format(FORMATO_FECHA));
        System.out.println("Reservas permitidas: desde " + DIAS_MAXIMOS_DE_ANTICIPACION
                + " días hasta " + HORAS_MINIMAS_ANTES_DE_SALIR + " horas antes de la salida.");
    }

    static void mostrarMenu() {
        System.out.println();
        linea();
        System.out.println("MENÚ PRINCIPAL");
        System.out.println("  1. Ver vuelos disponibles");
        System.out.println("  2. Ver mapa de asientos de un vuelo");
        System.out.println("  3. Realizar una reserva");
        System.out.println("  4. Consultar reservas realizadas");
        System.out.println("  5. Salir");
        linea();
    }

    static void mostrarVuelos() {
        System.out.println("\nVUELOS PROGRAMADOS");
        System.out.printf("%-3s %-8s %-30s %-14s %-17s %-8s %-10s %s%n",
                "N.", "Código", "Ruta", "Tipo", "Salida", "Precio", "Libres", "Estado");
        for (int i = 0; i < CODIGO_VUELO.length; i++) {
            System.out.printf("%-3d %-8s %-30s %-14s %-17s $%-7.2f %-10s %s%n",
                    i + 1, CODIGO_VUELO[i], RUTA_VUELO[i], nombreTipo(TIPO_VUELO[i]),
                    salidaVuelo[i].format(FORMATO_FECHA), PRECIO_VUELO[i],
                    asientosLibres(i) + "/" + CAPACIDAD, estadoReserva(i));
        }
    }

    static void verMapaDeAsientos() {
        mostrarVuelos();
        int vuelo = leerEntero("\nNúmero de vuelo: ", 1, CODIGO_VUELO.length) - 1;
        mostrarMapaAsientos(vuelo);
    }

    /** Dibuja el avión con ciclos anidados: [ ] libre, [X] ocupado. */
    static void mostrarMapaAsientos(int vuelo) {
        System.out.println("\nMapa de asientos del vuelo " + CODIGO_VUELO[vuelo]
                + "  ( [ ] libre   [X] ocupado )");
        System.out.println("        A    B       C    D");
        for (int fila = 0; fila < FILAS; fila++) {
            System.out.printf("Fila %2d ", fila + 1);
            for (int col = 0; col < ASIENTOS_POR_FILA; col++) {
                System.out.print(asientoOcupado[vuelo][fila][col] ? "[X]  " : "[ ]  ");
                if (col == 1) System.out.print("   "); // pasillo
            }
            System.out.println();
        }
        System.out.println("Asientos libres: " + asientosLibres(vuelo) + " de " + CAPACIDAD);
    }

    // =====================================================================
    //  Proceso de reserva
    // =====================================================================

    static void realizarReserva() {
        System.out.println("\nNUEVA RESERVA");

        // c) El tipo de boleto determina las rutas que se ofrecen.
        System.out.println("Tipo de boleto:  1. Nacional   2. Internacional");
        int tipoBoleto = leerEntero("Seleccione el tipo de boleto: ", 1, 2);
        int vuelo = elegirVuelo(tipoBoleto);
        if (vuelo == -1) return;

        // b) Verificar el tiempo permitido para reservar.
        if (!estaDentroDelTiempoDeReserva(vuelo)) {
            System.out.println("\n[RESERVA NO PERMITIDA] El vuelo " + CODIGO_VUELO[vuelo] + " sale el "
                    + salidaVuelo[vuelo].format(FORMATO_FECHA) + ". " + estadoReserva(vuelo) + ".");
            System.out.println("Solo se reserva entre " + DIAS_MAXIMOS_DE_ANTICIPACION + " días y "
                    + HORAS_MINIMAS_ANTES_DE_SALIR + " horas antes de la salida.");
            return;
        }

        // a) Verificar que queden asientos.
        if (asientosLibres(vuelo) == 0) {
            System.out.println("\n[VUELO LLENO] No quedan asientos disponibles en el vuelo " + CODIGO_VUELO[vuelo] + ".");
            return;
        }

        Reserva reserva = new Reserva();
        reserva.vuelo = vuelo;
        pedirDatosPasajero(reserva, tipoBoleto);
        elegirAsiento(reserva);
        pedirEquipaje(reserva, tipoBoleto);
        reserva.total = PRECIO_VUELO[vuelo];

        mostrarResumen(reserva);
        if (leerSiNo("¿Confirmar la reserva? (S/N): ")) {
            asientoOcupado[vuelo][reserva.fila][reserva.columna] = true;
            reserva.codigo = String.format("R%03d", totalReservas + 1);
            reservas[totalReservas] = reserva;
            totalReservas++;
            System.out.println("\n[RESERVA CONFIRMADA] Código de reserva: " + reserva.codigo);
        } else {
            System.out.println("\nReserva cancelada. El asiento queda libre.");
        }
    }

    /** Muestra solo los vuelos del tipo de boleto elegido. Devuelve -1 si el usuario vuelve al menú. */
    static int elegirVuelo(int tipoBoleto) {
        System.out.println("\nRutas disponibles para boleto " + nombreTipo(tipoBoleto) + ":");
        int[] opciones = new int[CODIGO_VUELO.length];
        int cantidad = 0;
        for (int i = 0; i < CODIGO_VUELO.length; i++) {
            if (TIPO_VUELO[i] == tipoBoleto) {
                opciones[cantidad] = i;
                cantidad++;
                System.out.printf("  %d. %s  %-28s salida %s  $%.2f  (%s)%n", cantidad, CODIGO_VUELO[i],
                        RUTA_VUELO[i], salidaVuelo[i].format(FORMATO_FECHA), PRECIO_VUELO[i], estadoReserva(i));
            }
        }
        System.out.println("  0. Volver al menú");
        int eleccion = leerEntero("Seleccione la ruta: ", 0, cantidad);
        return (eleccion == 0) ? -1 : opciones[eleccion - 1];
    }

    static void pedirDatosPasajero(Reserva reserva, int tipoBoleto) {
        System.out.println("\nDATOS DEL PASAJERO");
        reserva.nombre = leerTexto("Nombres y apellidos: ");
        if (tipoBoleto == NACIONAL) {
            reserva.documento = leerCedula("Cédula (10 dígitos): ");
        } else {
            reserva.documento = leerPasaporte("Pasaporte (6 a 9 letras o números): ");
        }
        reserva.edad = leerEntero("Edad: ", 0, 120);
        if (reserva.edad < 18) {
            System.out.println("  Aviso: el pasajero es menor de edad; debe viajar con autorización.");
        }
        reserva.telefono = leerTelefono("Teléfono celular (10 dígitos, empieza con 09): ");
        reserva.correo = leerCorreo("Correo electrónico: ");
    }

    static void elegirAsiento(Reserva reserva) {
        mostrarMapaAsientos(reserva.vuelo);
        while (true) {
            int fila = leerEntero("Fila (1-" + FILAS + "): ", 1, FILAS) - 1;
            int columna = leerLetraAsiento("Asiento (A-D): ");
            if (asientoOcupado[reserva.vuelo][fila][columna]) {
                System.out.println("  El asiento " + (fila + 1) + LETRAS_ASIENTO[columna]
                        + " ya está ocupado. Elija otro.");
            } else {
                reserva.fila = fila;
                reserva.columna = columna;
                return;
            }
        }
    }

    /** d) Controla la cantidad y el peso del equipaje según el tipo de boleto. */
    static void pedirEquipaje(Reserva reserva, int tipoBoleto) {
        int maxMaletas = (tipoBoleto == NACIONAL) ? MAX_MALETAS_NACIONAL : MAX_MALETAS_INTERNACIONAL;
        System.out.println("\nEQUIPAJE (boleto " + nombreTipo(tipoBoleto) + ": máximo " + maxMaletas
                + " maleta(s) de " + PESO_MAX_MALETA_KG + " kg y equipaje de mano de " + PESO_MAX_MANO_KG + " kg)");

        reserva.maletas = leerEntero("Cantidad de maletas a bodega (0-" + maxMaletas + "): ", 0, maxMaletas);
        reserva.pesoTotalMaletas = 0;
        for (int i = 1; i <= reserva.maletas; i++) {
            double peso = leerDecimal("Peso de la maleta " + i + " (kg): ", 0.1, PESO_MAX_MALETA_KG,
                    "supera el máximo permitido por maleta");
            reserva.pesoTotalMaletas += peso;
        }
        reserva.pesoMano = leerDecimal("Peso del equipaje de mano (kg): ", 0, PESO_MAX_MANO_KG,
                "supera el máximo permitido para equipaje de mano");
    }

    static void mostrarResumen(Reserva r) {
        System.out.println();
        linea();
        System.out.println("RESUMEN DE LA RESERVA");
        System.out.println("Pasajero : " + r.nombre + "  (" + r.documento + "), " + r.edad + " años");
        System.out.println("Contacto : " + r.telefono + " / " + r.correo);
        System.out.println("Vuelo    : " + CODIGO_VUELO[r.vuelo] + "  " + RUTA_VUELO[r.vuelo]
                + "  (" + nombreTipo(TIPO_VUELO[r.vuelo]) + ")");
        System.out.println("Salida   : " + salidaVuelo[r.vuelo].format(FORMATO_FECHA));
        System.out.println("Asiento  : " + (r.fila + 1) + LETRAS_ASIENTO[r.columna]);
        System.out.printf("Equipaje : %d maleta(s), %.1f kg en bodega; %.1f kg de mano%n",
                r.maletas, r.pesoTotalMaletas, r.pesoMano);
        System.out.printf("Total    : $%.2f%n", r.total);
        linea();
    }

    static void consultarReservas() {
        System.out.println("\nRESERVAS REALIZADAS: " + totalReservas);
        if (totalReservas == 0) {
            System.out.println("Todavía no hay reservas registradas.");
            return;
        }
        System.out.printf("%-6s %-26s %-12s %-8s %-8s %-10s %s%n",
                "Código", "Pasajero", "Documento", "Vuelo", "Asiento", "Maletas", "Total");
        double recaudado = 0;
        for (int i = 0; i < totalReservas; i++) {
            Reserva r = reservas[i];
            System.out.printf("%-6s %-26s %-12s %-8s %-8s %-10s $%.2f%n", r.codigo, r.nombre, r.documento,
                    CODIGO_VUELO[r.vuelo], (r.fila + 1) + "" + LETRAS_ASIENTO[r.columna],
                    r.maletas + " (" + r.pesoTotalMaletas + " kg)", r.total);
            recaudado += r.total;
        }
        System.out.printf("Total recaudado: $%.2f%n", recaudado);
    }

    // =====================================================================
    //  Reglas de negocio
    // =====================================================================

    /** b) Se reserva solo si faltan entre 24 horas y 30 días para la salida. */
    static boolean estaDentroDelTiempoDeReserva(int vuelo) {
        long horasRestantes = ChronoUnit.HOURS.between(LocalDateTime.now(), salidaVuelo[vuelo]);
        return horasRestantes >= HORAS_MINIMAS_ANTES_DE_SALIR
                && horasRestantes <= DIAS_MAXIMOS_DE_ANTICIPACION * 24L;
    }

    static String estadoReserva(int vuelo) {
        long horasRestantes = ChronoUnit.HOURS.between(LocalDateTime.now(), salidaVuelo[vuelo]);
        if (horasRestantes < HORAS_MINIMAS_ANTES_DE_SALIR) return "Reservas cerradas";
        if (horasRestantes > DIAS_MAXIMOS_DE_ANTICIPACION * 24L) return "Reservas aún no abiertas";
        if (asientosLibres(vuelo) == 0) return "Lleno";
        return "Abierto";
    }

    static int asientosLibres(int vuelo) {
        int libres = 0;
        for (int fila = 0; fila < FILAS; fila++) {
            for (int col = 0; col < ASIENTOS_POR_FILA; col++) {
                if (!asientoOcupado[vuelo][fila][col]) libres++;
            }
        }
        return libres;
    }

    static String nombreTipo(int tipo) {
        return (tipo == NACIONAL) ? "Nacional" : "Internacional";
    }

    // =====================================================================
    //  Lectura y validación de datos
    // =====================================================================

    static int leerEntero(String mensaje, int minimo, int maximo) {
        while (true) {
            System.out.print(mensaje);
            String entrada = teclado.nextLine().trim();
            try {
                int valor = Integer.parseInt(entrada);
                if (valor >= minimo && valor <= maximo) return valor;
            } catch (NumberFormatException e) {
                // se informa abajo
            }
            System.out.println("  Valor no válido. Ingrese un número entre " + minimo + " y " + maximo + ".");
        }
    }

    static double leerDecimal(String mensaje, double minimo, double maximo, String motivoExceso) {
        while (true) {
            System.out.print(mensaje);
            String entrada = teclado.nextLine().trim().replace(',', '.');
            try {
                double valor = Double.parseDouble(entrada);
                if (valor > maximo) {
                    System.out.println("  " + valor + " kg " + motivoExceso + " (" + maximo + " kg).");
                } else if (valor < minimo) {
                    System.out.println("  El valor debe ser al menos " + minimo + ".");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.println("  Ingrese un número válido, por ejemplo 18.5");
            }
        }
    }

    static String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = teclado.nextLine().trim();
            if (texto.length() >= 3) return texto;
            System.out.println("  El dato es obligatorio (mínimo 3 caracteres).");
        }
    }

    static String leerCedula(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String cedula = teclado.nextLine().trim();
            if (cedula.matches("\\d{10}")) return cedula;
            System.out.println("  La cédula debe tener exactamente 10 dígitos.");
        }
    }

    static String leerPasaporte(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String pasaporte = teclado.nextLine().trim().toUpperCase();
            if (pasaporte.matches("[A-Z0-9]{6,9}")) return pasaporte;
            System.out.println("  El pasaporte debe tener de 6 a 9 letras o números.");
        }
    }

    static String leerTelefono(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String telefono = teclado.nextLine().trim();
            if (telefono.matches("09\\d{8}")) return telefono;
            System.out.println("  El celular debe tener 10 dígitos y empezar con 09.");
        }
    }

    static String leerCorreo(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String correo = teclado.nextLine().trim();
            if (correo.matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+")) return correo;
            System.out.println("  Correo no válido. Ejemplo: nombre@correo.com");
        }
    }

    static int leerLetraAsiento(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String letra = teclado.nextLine().trim().toUpperCase();
            for (int i = 0; i < LETRAS_ASIENTO.length; i++) {
                if (letra.equals(String.valueOf(LETRAS_ASIENTO[i]))) return i;
            }
            System.out.println("  Ingrese una letra de la A a la D.");
        }
    }

    static boolean leerSiNo(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String respuesta = teclado.nextLine().trim().toUpperCase();
            if (respuesta.equals("S")) return true;
            if (respuesta.equals("N")) return false;
            System.out.println("  Responda S o N.");
        }
    }

    static void linea() {
        System.out.println("==========================================================================");
    }
}
