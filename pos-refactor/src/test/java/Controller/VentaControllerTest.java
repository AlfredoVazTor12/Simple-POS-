package Controller;

import Model.DetallesFactura;
import Model.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VentaControllerTest {

    private VentaController ventaController;

    @BeforeEach
    void setUp() {
        ventaController = new VentaController();
    }

    @Test
    void testCalcularSubtotalVariosProductos() {
        List<DetallesFactura> carrito = new ArrayList<>();
        carrito.add(new DetallesFactura(0, 1, 2, 1199.00, 0));
        carrito.add(new DetallesFactura(0, 4, 1, 899.00, 0));

        assertEquals(3297.00, ventaController.calcularSubtotal(carrito), 0.001);
    }

    @Test
    void testCalcularSubtotalCarritoVacioYNulo() {
        assertEquals(0.0, ventaController.calcularSubtotal(new ArrayList<>()), 0.001);
        assertEquals(0.0, ventaController.calcularSubtotal(null), 0.001);
    }

    @Test
    void testCalcularTotalConIVA() {
        assertEquals(1160.00, ventaController.calcularTotal(1000.00), 0.001);
    }

    @Test
    void testHayStockDisponibleValido() {
        Producto juego = new Producto(1, "Elden Ring", "PC", "FromSoftware", 10, 1199.00);

        assertTrue(ventaController.hayStock(juego, 5));
        assertTrue(ventaController.hayStock(juego, 10));
    }

    @Test
    void testHayStockInsuficienteOInvalido() {
        Producto juego = new Producto(1, "Elden Ring", "PC", "FromSoftware", 3, 1199.00);

        assertFalse(ventaController.hayStock(juego, 4));
        assertFalse(ventaController.hayStock(juego, 0));
        assertFalse(ventaController.hayStock(juego, -2));
        assertFalse(ventaController.hayStock(null, 1));
    }
}