import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

public class App {

    public static void main(String[] args) {

        System.out.println("=== DBComponent Demo ===");
        System.out.println();

        testPostgres();
        testSQLite();
        testMysql();
    }

    private static void testPostgres() {
        System.out.println("--- Probando con PostgreSQL ---");
        System.out.println();

        DbComponent<PostgresAdapter> db = new DbComponent<>(
            PostgresAdapter.class,
            "jdbc:postgresql://localhost:5432/nombre_de_tu_bd",
            "postgres",
            "tu_contraseña"
        );

        try {
            // Probar query normal
            System.out.println("Ejecutando getAllGames...");
            List<Map<String, Object>> games = (List<Map<String, Object>>) db.query("getAllGames");
            System.out.println("Juegos encontrados: " + games.size());
            for (Map<String, Object> game : games) {
                System.out.println("  " + game);
            }
            System.out.println();

            // Probar query con filtro
            System.out.println("Ejecutando getGameCount...");
            List<Map<String, Object>> count = (List<Map<String, Object>>) db.query("getGameCount");
            System.out.println("Resultado: " + count.get(0));
            System.out.println();

            // Probar transaccion
            System.out.println("Ejecutando transaccion...");
            Object transResult = db.transaction(new String[]{"insertGame", "getAllGames"});
            System.out.println("Transaccion exitosa: " + transResult);
            System.out.println();

            // Probar query inexistente
            System.out.println("Probando query inexistente...");
            try {
                db.query("queryQueNoExiste");
            } catch (Exception e) {
                System.out.println("Error esperado: " + e.getMessage());
            }
            System.out.println();

        } catch (Exception e) {
            System.err.println("Error en prueba PostgreSQL: " + e.getMessage());
        } finally {
            db.shutdown();
            System.out.println("Pool PostgreSQL cerrado.");
            System.out.println();
        }
    }

    private static void testSQLite() {
        System.out.println("--- Probando con SQLite ---");
        System.out.println();

        setupSQLite();

        DbComponent<SQLiteAdapter> db = new DbComponent<>(
            SQLiteAdapter.class,
            "jdbc:sqlite:test.db",
            "",
            ""
        );

        try {
            System.out.println("Ejecutando getAllGames en SQLite...");
            List<Map<String, Object>> games = (List<Map<String, Object>>) db.query("getAllGames");
            System.out.println("Juegos encontrados: " + games.size());
            for (Map<String, Object> game : games) {
                System.out.println("  " + game);
            }
            System.out.println();

            System.out.println("Ejecutando getGameCount en SQLite...");
            List<Map<String, Object>> count = (List<Map<String, Object>>) db.query("getGameCount");
            System.out.println("Resultado: " + count.get(0));
            System.out.println();

        } catch (Exception e) {
            System.err.println("Error en prueba SQLite: " + e.getMessage());
        } finally {
            db.shutdown();
            System.out.println("Pool SQLite cerrado.");
            System.out.println();
        }
    }

    private static void setupSQLite() {
        System.out.println("Preparando base de datos SQLite...");
        try {
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection("jdbc:sqlite:test.db");
            Statement stmt = conn.createStatement();

            stmt.execute("DROP TABLE IF EXISTS juegos");
            stmt.execute(
                "CREATE TABLE juegos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT, " +
                "plataforma TEXT, " +
                "fecha_publicacion TEXT, " +
                "categoria TEXT)"
            );
            stmt.execute("INSERT INTO juegos VALUES (1, 'Zelda', 'Switch', '2017-03-03', 'Aventura')");
            stmt.execute("INSERT INTO juegos VALUES (2, 'God of War', 'PS4', '2018-04-20', 'Accion')");
            stmt.execute("INSERT INTO juegos VALUES (3, 'Minecraft', 'PC', '2011-11-18', 'Sandbox')");

            stmt.close();
            conn.close();
            System.out.println("Base de datos SQLite lista.");
            System.out.println();
        } catch (Exception e) {
            System.err.println("Error preparando SQLite: " + e.getMessage());
        }
    }

    private static void testMysql() {
    System.out.println("--- Probando con MySQL ---");
    System.out.println();

    DbComponent<MysqlAdapter> db = new DbComponent<>(
        MysqlAdapter.class,
        "jdbc:mysql://localhost:3306/nombre_de_tu_bd",
        "root",
        "tu_contraseña"
    );

    try {
        // Query básica
        System.out.println("Ejecutando getAllGames...");
        List<Map<String, Object>> games = (List<Map<String, Object>>) db.query("getAllGames");
        System.out.println("Juegos encontrados: " + games.size());
        for (Map<String, Object> game : games) {
            System.out.println("  " + game);
        }
        System.out.println();

        // Contar registros
        System.out.println("Ejecutando getGameCount...");
        List<Map<String, Object>> count = (List<Map<String, Object>>) db.query("getGameCount");
        System.out.println("Resultado: " + count.get(0));
        System.out.println();

        // Transacción
        System.out.println("Ejecutando transaccion...");
        Object transResult = db.transaction(new String[]{"insertGame", "getAllGames"});
        System.out.println("Transaccion exitosa: " + transResult);
        System.out.println();

    } catch (Exception e) {
        System.err.println("Error en prueba MySQL: " + e.getMessage());
    } finally {
        db.shutdown();
        System.out.println("Pool MySQL cerrado.");
        System.out.println();
    }
}
}