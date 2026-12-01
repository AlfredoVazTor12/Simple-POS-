import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @Test
    void subtotalSumaVariosLibros() {
        List<OldMain.Item> carrito = List.of(
            new OldMain.Item("A", 2, 100.0),   // 200
            new OldMain.Item("B", 1, 50.0));   // 50
        assertEquals(250.0, OldMain.calcularSubtotal(carrito), 0.001);
    }

    @Test
    void subtotalDeCarritoVacioEsCero() {
        assertEquals(0.0, OldMain.calcularSubtotal(new ArrayList<>()), 0.001);
    }

    @Test
    void totalAgregaIvaDel16() {
        assertEquals(116.0, OldMain.calcularTotal(100.0), 0.001);
    }

    @Test
    void buscarIgnoraMayusculas() {
        List<OldMain.Producto> l = List.of(new OldMain.Producto("El principito", 120, 5));
        assertNotNull(OldMain.buscar(l, "EL PRINCIPITO"));
    }

    @Test
    void buscarDevuelveNullSiNoExiste() {
        assertNull(OldMain.buscar(new ArrayList<>(), "X"));
    }

    @Test
    void hayStockValidaCantidades() {
        OldMain.Producto p = new OldMain.Producto("L", 10, 3);
        assertTrue(OldMain.hayStock(p, 3));
        assertFalse(OldMain.hayStock(p, 4));
        assertFalse(OldMain.hayStock(p, 0));
        assertFalse(OldMain.hayStock(p, -1));
        assertFalse(OldMain.hayStock(null, 1));
    }

    @Test
    void soloAceptaEfectivoOTarjeta() {
        assertTrue(OldMain.metodoPagoValido("efectivo"));
        assertTrue(OldMain.metodoPagoValido("tarjeta"));
        assertFalse(OldMain.metodoPagoValido("cheque"));
    }

    @Test
    void guardarYCargarMantieneDatos(@TempDir Path dir) throws Exception {
        String ruta = dir.resolve("p.config").toString();
        OldMain.guardarProductos(List.of(new OldMain.Producto("Libro", 99.5, 3)), ruta);

        OldMain.Producto p = OldMain.cargarProductos(ruta).get(0);
        assertEquals("Libro", p.nombre);
        assertEquals(99.5, p.precio, 0.001);
        assertEquals(3, p.cantidad);
    }

    @Test
    void corteRenombraElArchivoActual(@TempDir Path dir) throws Exception {
        Path actual = dir.resolve("ventas_actual.txt");
        Files.writeString(actual, "venta");

        assertTrue(OldMain.corte(actual.toString(), dir.toString()));
        assertFalse(Files.exists(actual));   // la próxima venta creará uno nuevo
    }

    @Test
    void corteSinVentasDevuelveFalse(@TempDir Path dir) {
        assertFalse(OldMain.corte(dir.resolve("no_existe.txt").toString(), dir.toString()));
    }

    @Test
    void cargarIgnoraComentariosYLineasVacias(@TempDir Path dir) throws Exception {
        Path cfg = dir.resolve("p.config");
        Files.writeString(cfg, "# comentario\n\nEl principito = 120.50, 5\n");

        List<OldMain.Producto> l = OldMain.cargarProductos(cfg.toString());
        assertEquals(1, l.size());
        assertEquals("El principito", l.get(0).nombre);
        assertEquals(120.50, l.get(0).precio, 0.001);
        assertEquals(5, l.get(0).cantidad);
    }

    @Test
    void registrarVentaAgregaAlFinalDelArchivo(@TempDir Path dir) throws Exception {
        String archivo = dir.resolve("ventas.txt").toString();
        List<OldMain.Item> carrito = List.of(new OldMain.Item("A", 2, 100.0));

        OldMain.registrarVenta(carrito, 232.0, "tarjeta", archivo);
        OldMain.registrarVenta(carrito, 232.0, "efectivo", archivo);

        String texto = Files.readString(Path.of(archivo));
        assertTrue(texto.contains("A x2"));
        assertTrue(texto.contains("TARJETA"));
        assertTrue(texto.contains("EFECTIVO"));
    }
}
