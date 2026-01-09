
import acceso2.ConexionMySQL;
import modelo.Jugador;
import xml.LectorXML;

import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    // Carpeta donde están los XML
    static final String RUTA_XML = "equipos";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        ConexionMySQL db = new ConexionMySQL(
                "francisco",        // usuario local
                "MiClave123",       // contraseña local
                "equiposdb"         // base de datos local
        );




        try {
            db.conectar();
            System.out.println("Conectado a Oracle correctamente");

            int opcion;

            do {
                System.out.println("""
                ----------------------------
                1. Recorrer directorio y crear tablas
                2. Rellenar datos en tabla
                3. Mostrar equipo
                4. Eliminar todas las tablas
                5. Salir
                ----------------------------
                """);

                opcion = sc.nextInt();
                sc.nextLine(); // limpiar buffer

                switch (opcion) {
                    case 1 -> crearTablas(db);
                    case 2 -> rellenarTabla(db, sc);
                    case 3 -> mostrarEquipo(db, sc);
                    case 4 -> eliminarTablas(db);
                    case 5 -> System.out.println("Saliendo...");
                    default -> System.out.println("Opción incorrecta");
                }

            } while (opcion != 5);

            db.desconectar();

        } catch (SQLException e) {
            System.out.println("Error BD: " + e.getMessage());
        }
    }

    // OPCIÓN 1
    private static void crearTablas(ConexionMySQL db) throws SQLException {
        File carpeta = new File(RUTA_XML);

        if (!carpeta.exists()) {
            System.out.println("No existe la carpeta equipos");
            return;
        }

        for (File f : carpeta.listFiles()) {
            if (f.getName().endsWith(".xml")) {
                String nombreTabla = f.getName().replace(".xml", "").toUpperCase();
                db.crearTabla(nombreTabla);
                System.out.println("Tabla creada: " + nombreTabla);
            }
        }
    }

    // OPCIÓN 2
    private static void rellenarTabla(ConexionMySQL db, Scanner sc) throws SQLException {
        System.out.print("Nombre del equipo (sin .xml): ");
        String equipo = sc.nextLine().toUpperCase();

        String ruta = RUTA_XML + "/" + equipo + ".xml";

        ArrayList<Jugador> jugadores = LectorXML.leerJugadores(ruta);

        for (Jugador j : jugadores) {
            db.insertarJugador(
                    equipo,
                    j.nombre,
                    j.dorsal,
                    j.demarcacion,
                    j.nacimiento
            );
        }

        System.out.println("Datos insertados en " + equipo);
    }

    // OPCIÓN 3
    private static void mostrarEquipo(ConexionMySQL db, Scanner sc) throws SQLException {
        System.out.print("Nombre del equipo: ");
        String equipo = sc.nextLine().toUpperCase();

        ResultSet rs = db.mostrarEquipo(equipo);

        System.out.println("NOMBRE | DORSAL | DEMARCACIÓN | NACIMIENTO");
        System.out.println("------------------------------------------");

        while (rs.next()) {
            System.out.println(
                    rs.getString("nombre") + " | " +
                            rs.getInt("dorsal") + " | " +
                            rs.getString("demarcacion") + " | " +
                            rs.getString("nacimiento")
            );
        }
    }

    // OPCIÓN 4
    private static void eliminarTablas(ConexionMySQL db) throws SQLException {
        db.borrarTablas();
        System.out.println("Todas las tablas eliminadas");
    }
}
