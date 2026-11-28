package Database;

import java.net.ConnectException;
import java.sql.DriverManager;
import java.sql.SQLException;


public class Connection {
    /*
    aqui va la coneccion de la base de datos con sigleton
     */
    private static Connection instancia;
    private java.sql.Connection conexion;

    private static final String HOST = System.getenv().getOrDefault("DB_HOST", "localhost");
    private static final String PORT = System.getenv().getOrDefault("DB_PORT", "13306");
    private static final String DB   = System.getenv().getOrDefault("DB_NAME", "tienda_videojuegos");
    private static final String USER = System.getenv().getOrDefault("DB_USER", "root");
    private static final String PASS = System.getenv().getOrDefault("DB_PASS", "root123");

    private static final String URL = "jdbc:mysql://localhost:13306/tienda_videojuegos"

}
