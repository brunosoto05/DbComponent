import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class App {

    private static final String CONFIG_PATH  = "config.json";
    private static final String QUERIES_PATH = "src/queries.properties"; 
    private static JsonObject config;

    public static void main(String[] args) {
        config = loadConfig(CONFIG_PATH);

        Printer.header("DBComponent Demo");
        testPostgres();
        AdapterPool.reset();
        testSQLite();
        AdapterPool.reset();
        testMySQL();
    }

    private static JsonObject loadConfig(String path) {
        try (FileReader reader = new FileReader(path)) {
            return new Gson().fromJson(reader, JsonObject.class);
        } catch (Exception e) {
            System.err.println("Error al cargar config.json: " + e.getMessage());
            System.exit(1);
            return null;
        }
    }

    private static void testPostgres() {
        Printer.section("PostgreSQL");

        JsonObject pg = config.getAsJsonObject("postgres");
        DbComponent<PostgresAdapter> db = new DbComponent<>(
            PostgresAdapter.class,
            pg.get("url").getAsString(),
            pg.get("user").getAsString(),
            pg.get("password").getAsString(),
            QUERIES_PATH  // queries como argumento
        );

        try {
            Printer.info("query", "getAllGames");
            List<Map<String, Object>> games = (List<Map<String, Object>>) db.query("getAllGames");
            Printer.success(games.size() + " juegos encontrados");
            int i = 1;
            for (Map<String, Object> game : games) {
                Printer.row(i++, game.get("titulo") + " - " + game.get("plataforma"));
            }
            System.out.println();

            // Query con parametros
            Printer.info("query", "getGameById (id=1)");
            Map<String, Object> params = new HashMap<>();
            params.put("id", 1);
            List<Map<String, Object>> byId = (List<Map<String, Object>>) db.query("getGameById", params);
            Printer.success("resultado: " + byId.get(0).get("titulo"));
            System.out.println();

            Printer.info("query", "getGameCount");
            List<Map<String, Object>> count = (List<Map<String, Object>>) db.query("getGameCount");
            Printer.success("count = " + count.get(0).get("count"));
            System.out.println();

            Printer.info("transaction", "insertGame + getAllGames");
            db.transaction(new String[]{"insertGame", "getAllGames"});
            Printer.success("transaccion exitosa");
            System.out.println();

            Printer.info("query", "queryQueNoExiste");
            try {
                db.query("queryQueNoExiste");
            } catch (Exception e) {
                Printer.error("error esperado: " + e.getMessage());
            }
            System.out.println();

        } catch (Exception e) {
            Printer.error(e.getMessage());
        } finally {
            db.shutdown();
            Printer.done("Pool PostgreSQL cerrado");
        }
    }

    private static void testSQLite() {
        Printer.section("SQLite");
        setupSQLite();

        JsonObject sq = config.getAsJsonObject("sqlite");
        DbComponent<SQLiteAdapter> db = new DbComponent<>(
            SQLiteAdapter.class,
            sq.get("url").getAsString(),
            sq.get("user").getAsString(),
            sq.get("password").getAsString(),
            QUERIES_PATH  // mismo archivo de queries, diferente adapter
        );

        try {
            Printer.info("query", "getAllGames");
            List<Map<String, Object>> games = (List<Map<String, Object>>) db.query("getAllGames");
            Printer.success(games.size() + " juegos encontrados");
            int i = 1;
            for (Map<String, Object> game : games) {
                Printer.row(i++, game.get("titulo") + " - " + game.get("plataforma"));
            }
            System.out.println();

            Printer.info("query", "getGameCount");
            List<Map<String, Object>> count = (List<Map<String, Object>>) db.query("getGameCount");
            Printer.success("count = " + count.get(0).get("COUNT(*)"));
            System.out.println();

        } catch (Exception e) {
            Printer.error(e.getMessage());
        } finally {
            db.shutdown();
            Printer.done("Pool SQLite cerrado");
        }
    }

    private static void testMySQL() {
        Printer.section("MySQL");

        JsonObject my = config.getAsJsonObject("mysql");
        DbComponent<MysqlAdapter> db = new DbComponent<>(
            MysqlAdapter.class,
            my.get("url").getAsString(),
            my.get("user").getAsString(),
            my.get("password").getAsString(),
            QUERIES_PATH
        );

        try {
            Printer.info("query", "getAllGames");
            List<Map<String, Object>> games = (List<Map<String, Object>>) db.query("getAllGames");
            Printer.success(games.size() + " juegos encontrados");
            int i = 1;
            for (Map<String, Object> game : games) {
                Printer.row(i++, game.get("titulo") + " - " + game.get("plataforma"));
            }
            System.out.println();

        } catch (Exception e) {
            Printer.warning("servidor MySQL no disponible en este entorno");
            System.out.println();
        } finally {
            db.shutdown();
            Printer.done("Pool MySQL cerrado");
        }
    }

    private static void setupSQLite() {
        try {
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection("jdbc:sqlite:test.db");
            Statement stmt = conn.createStatement();
            stmt.execute("DROP TABLE IF EXISTS juego");
            stmt.execute(
                "CREATE TABLE juego (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "titulo TEXT, plataforma TEXT, " +
                "fecha_lanzamiento TEXT, genero TEXT)"
            );
            stmt.execute("INSERT INTO juego VALUES (1, 'Zelda', 'Switch', '2017-03-03', 'Aventura')");
            stmt.execute("INSERT INTO juego VALUES (2, 'God of War', 'PS4', '2018-04-20', 'Accion')");
            stmt.execute("INSERT INTO juego VALUES (3, 'Minecraft', 'PC', '2011-11-18', 'Sandbox')");
            stmt.close();
            conn.close();
            Printer.success("base de datos SQLite lista");
            System.out.println();
        } catch (Exception e) {
            Printer.error("Error preparando SQLite: " + e.getMessage());
        }
    }
}