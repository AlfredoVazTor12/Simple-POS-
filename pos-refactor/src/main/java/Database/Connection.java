package Database;

import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;


public class Connection {
    /*
    aqui va la coneccion de la base de datos con sigleton
     */
    private static Connection instancia;
    private final java.sql.Connection conexion;

    private static final String HOST = System.getenv().getOrDefault("DB_HOST", "localhost");
    private static final String PORT = System.getenv().getOrDefault("DB_PORT", "13306");
    private static final String DB   = System.getenv().getOrDefault("DB_NAME", "tienda_videojuegos");
    private static final String USER = System.getenv().getOrDefault("DB_USER", "root");
    private static final String PASS = System.getenv().getOrDefault("DB_PASS", "root123");

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private Connection(){
        try {
            this.conexion = DriverManager.getConnection(URL,USER,PASS);
        } catch (SQLException e) {
            throw new RuntimeException("Error al conectar con la base de datos");
        }
    }

    public static synchronized Connection getInstance(){
        if (instancia == null || instancia.estaCerrada()){
            instancia = new Connection();
        }
        return instancia;
    }

    public java.sql.Connection getConnection() {
        return conexion;
    }

    public boolean estaCerrada() {
        try {
            return conexion == null || conexion.isClosed();
        } catch (SQLException e) {
            return true;
        }
    }

    public PreparedStatement Query(String query, Object... params) throws SQLException{
        java.sql.Connection connection = getInstance().getConnection();
        PreparedStatement stmt = connection.prepareStatement(query);

        for (int i = 0; i < params.length; i++){
            stmt.setObject(i + 1, params[i]);
        }

        return stmt;
    }

    public PreparedStatement QueryWithKeys(String sql, Object... params) throws SQLException {
        PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
        return stmt;
    }

}
