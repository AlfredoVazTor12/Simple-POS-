import Database.*;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        if (Connection.getInstance().getConnection() != null) {
            System.out.println("Conectado a MySQL al 100%");
        }

        Actions actions = new Actions();
        actions.crearUsuario("beto","beto1234", false);
    }
}