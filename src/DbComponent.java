import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Map;

public class DbComponent<T extends IAdapter> {

    private AdapterPool pool;
    private Map<String, String> queries;
    private String url;
    private String user;
    private String password;
    private static final int DEFAULT_POOL_SIZE = 5;
    private static final String QUERIES_PATH = "src/queries.json";

    public DbComponent(Class<T> adapterClass, String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.queries = loadQueries(QUERIES_PATH);
        AdapterPool.reset();
        this.pool = AdapterPool.getInstance(adapterClass, url, user, password, DEFAULT_POOL_SIZE);
    }

    public Object query(String queryName) throws Exception {
        if (!queries.containsKey(queryName)) {
            throw new Exception("Query no encontrada: " + queryName);
        }
        String sql = queries.get(queryName);
        IAdapter adapter = pool.getAdapter();
        if (adapter == null) {
            throw new Exception("No hay adapters disponibles en el pool");
        }
        try {
            return adapter.executeQuery(sql);
        } finally {
            pool.returnAdapter(adapter);
        }
    }

    public Object transaction(String[] queryNames) throws Exception {
        for (String queryName : queryNames) {
            if (!queries.containsKey(queryName)) {
                throw new Exception("Query no encontrada en transaccion: " + queryName);
            }
        }
        String[] sqlQueries = new String[queryNames.length];
        for (int i = 0; i < queryNames.length; i++) {
            sqlQueries[i] = queries.get(queryNames[i]);
        }
        IAdapter adapter = pool.getAdapter();
        if (adapter == null) {
            throw new Exception("No hay adapters disponibles en el pool");
        }
        try {
            return adapter.executeTransaction(sqlQueries);
        } finally {
            pool.returnAdapter(adapter);
        }
    }

    private Map<String, String> loadQueries(String filePath) {
        Gson gson = new Gson();
        try (FileReader reader = new FileReader(filePath)) {
            Type type = new TypeToken<Map<String, String>>(){}.getType();
            return gson.fromJson(reader, type);
        } catch (IOException e) {
            System.err.println("Error al cargar queries: " + e.getMessage());
            System.exit(1);
            return null;
        }
    }

    public void shutdown() {
        pool.shutdownPool();
    }

    public int getAvailableAdapters() {
        return pool.getAvailableCount();
    }

    public boolean hasQuery(String queryName) {
        return queries.containsKey(queryName);
    }
}