package Database;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Actions {
    /*
    aqui van las acciones relacionadas con la base de datos(CRUD)
     */
    Connection connection;

    public Actions(){
        this.connection = Connection.getInstance();
    }

    //create
    public void crearUsuario(String usuario, String contrasenia, boolean administrador) throws SQLException, SQLException {
        try (PreparedStatement stmt = connection.Query(
                "INSERT INTO usuario (usuario, contrasenia, administrador) VALUES (?, ?, ?)",
                usuario, contrasenia, administrador)) {
            stmt.executeUpdate();
        }
    }

    //read

    //uptade

    //delete

}
