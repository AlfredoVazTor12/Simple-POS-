package Controller;

import Database.Actions;
import Model.Usuario;
import java.sql.SQLException;

public class AutentificacionController {

    private final Actions actions;

    public AutentificacionController() {
        this.actions = new Actions();
    }

    public Usuario login(String usuario, String contrasenia) throws SQLException {
        if (usuario == null || usuario.trim().isEmpty() || contrasenia == null || contrasenia.trim().isEmpty()) {
            throw new IllegalArgumentException("Usuario y contraseña no pueden estar vacíos.");
        }
        return actions.buscarUsuarioLogin(usuario.trim(), contrasenia.trim());
    }
}