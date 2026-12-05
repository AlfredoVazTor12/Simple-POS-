package Controller;

import Database.Actions;
import Model.Producto;
import java.sql.SQLException;
import java.util.List;

public class InventarioController {

    private final Actions actions;

    public InventarioController() {
        this.actions = new Actions();
    }

    public List<Producto> obtenerProductos() throws SQLException {
        return actions.leerProductos();
    }

    public void registrarProducto(String titulo, String plataforma, String desarrollador, int stock, double precio) throws SQLException {
        validarDatos(titulo, plataforma, desarrollador, stock, precio);
        actions.crearProducto(titulo.trim(), plataforma.trim(), desarrollador.trim(), stock, precio);
    }

    public void modificarProducto(int idProducto, String titulo, String plataforma, String desarrollador, int stock, double precio) throws SQLException {
        if (idProducto <= 0) {
            throw new IllegalArgumentException("ID de producto inválido.");
        }
        validarDatos(titulo, plataforma, desarrollador, stock, precio);
        actions.actualizarProducto(idProducto, titulo.trim(), plataforma.trim(), desarrollador.trim(), stock, precio);
    }

    public void borrarProducto(int idProducto) throws SQLException {
        if (idProducto <= 0) {
            throw new IllegalArgumentException("Selecciona un producto válido para eliminar.");
        }
        actions.eliminarProducto(idProducto);
    }

    private void validarDatos(String titulo, String plataforma, String desarrollador, int stock, double precio) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título del videojuego es obligatorio.");
        }
        if (plataforma == null || plataforma.trim().isEmpty()) {
            throw new IllegalArgumentException("La plataforma es obligatoria.");
        }
        if (desarrollador == null || desarrollador.trim().isEmpty()) {
            throw new IllegalArgumentException("El desarrollador es obligatorio.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        if (precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0.");
        }
    }
}