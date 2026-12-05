package View;

import Controller.InventarioController;
import Controller.VentaController;
import Model.DetallesFactura;
import Model.Producto;
import Model.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class POSView extends JFrame {

    private final Usuario usuarioActual;
    private final InventarioController inventarioController;
    private final VentaController ventaController;

    private final DefaultTableModel modeloCatalogo;
    private final DefaultTableModel modeloCarrito;
    private final JTable tablaCatalogo;
    private final JTable tablaCarrito;

    private final JSpinner spnCantidad;
    private final JLabel lblSubtotal;
    private final JLabel lblIva;
    private final JLabel lblTotal;

    private List<Producto> listaProductos = new ArrayList<>();
    private final List<DetallesFactura> carrito = new ArrayList<>();
    private final List<String> nombresCarrito = new ArrayList<>();

    public POSView(Usuario usuario) {
        this.usuarioActual = usuario;
        this.inventarioController = new InventarioController();
        this.ventaController = new VentaController();

        setTitle("Caja POS - Usuario: " + usuario.getUsuario());
        setSize(950, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Barra superior
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        topPanel.add(new JLabel("Punto de Venta - Tienda de Videojuegos"), BorderLayout.WEST);

        JPanel botonesTop = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (usuarioActual.isAdministrador()) {
            JButton btnVolverAdmin = new JButton("Volver a Administración");
            btnVolverAdmin.addActionListener(e -> {
                dispose();
                new AdminView(usuarioActual).setVisible(true);
            });
            botonesTop.add(btnVolverAdmin);
        }

        JButton btnSalir = new JButton("Cerrar Sesión");
        btnSalir.addActionListener(e -> {
            dispose();
            new LoginView().setVisible(true);
        });
        botonesTop.add(btnSalir);
        topPanel.add(botonesTop, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Panel central dividido
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.55);

        // --- IZQUIERDA: CATÁLOGO ---
        JPanel panelIzq = new JPanel(new BorderLayout(5, 5));
        panelIzq.setBorder(BorderFactory.createTitledBorder("Catálogo Disponible"));

        modeloCatalogo = new DefaultTableModel(new String[]{"ID", "Título", "Plataforma", "Stock", "Precio"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaCatalogo = new JTable(modeloCatalogo);
        panelIzq.add(new JScrollPane(tablaCatalogo), BorderLayout.CENTER);

        JPanel panelAgregar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelAgregar.add(new JLabel("Cantidad:"));
        spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        panelAgregar.add(spnCantidad);

        JButton btnAgregar = new JButton("Agregar al Carrito");
        btnAgregar.addActionListener(e -> agregarAlCarrito());
        panelAgregar.add(btnAgregar);
        panelIzq.add(panelAgregar, BorderLayout.SOUTH);

        // --- DERECHA: CARRITO ---
        JPanel panelDer = new JPanel(new BorderLayout(5, 5));
        panelDer.setBorder(BorderFactory.createTitledBorder("Carrito Actual"));

        modeloCarrito = new DefaultTableModel(new String[]{"Juego", "Cant.", "P. Unit", "Importe"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaCarrito = new JTable(modeloCarrito);
        panelDer.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);

        JPanel panelCobro = new JPanel(new BorderLayout(5, 5));
        JPanel panelTotales = new JPanel(new GridLayout(3, 1));
        lblSubtotal = new JLabel("Subtotal: $0.00");
        lblIva = new JLabel("IVA (16%): $0.00");
        lblTotal = new JLabel("TOTAL: $0.00");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 15));
        panelTotales.add(lblSubtotal);
        panelTotales.add(lblIva);
        panelTotales.add(lblTotal);

        JPanel panelBotonesCarrito = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnQuitar = new JButton("Quitar");
        btnQuitar.addActionListener(e -> quitarDelCarrito());

        JButton btnCobrar = new JButton("Cobrar Venta");
        btnCobrar.addActionListener(e -> cobrarVenta());

        panelBotonesCarrito.add(btnQuitar);
        panelBotonesCarrito.add(btnCobrar);

        panelCobro.add(panelTotales, BorderLayout.WEST);
        panelCobro.add(panelBotonesCarrito, BorderLayout.EAST);
        panelDer.add(panelCobro, BorderLayout.SOUTH);

        splitPane.setLeftComponent(panelIzq);
        splitPane.setRightComponent(panelDer);
        add(splitPane, BorderLayout.CENTER);

        cargarCatalogo();
    }

    private void cargarCatalogo() {
        try {
            listaProductos = inventarioController.obtenerProductos();
            modeloCatalogo.setRowCount(0);
            for (Producto p : listaProductos) {
                modeloCatalogo.addRow(new Object[]{
                        p.getIdProducto(), p.getTitulo(), p.getPlataforma(), p.getStock(), String.format("$%.2f", p.getPrecio())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar productos: " + ex.getMessage());
        }
    }

    private void agregarAlCarrito() {
        int fila = tablaCatalogo.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un videojuego del catálogo.");
            return;
        }

        Producto seleccionado = listaProductos.get(fila);
        int cantidad = (int) spnCantidad.getValue();

        int yaEnCarrito = 0;
        for (DetallesFactura d : carrito) {
            if (d.getIdProducto() == seleccionado.getIdProducto()) {
                yaEnCarrito += d.getCantidad();
            }
        }

        if (!ventaController.hayStock(seleccionado, cantidad + yaEnCarrito)) {
            JOptionPane.showMessageDialog(this, "Stock insuficiente. Disponible: " + seleccionado.getStock());
            return;
        }

        DetallesFactura detalle = new DetallesFactura(0, seleccionado.getIdProducto(), cantidad, seleccionado.getPrecio(), 0);
        carrito.add(detalle);
        nombresCarrito.add(seleccionado.getTitulo());

        actualizarVistaCarrito();
    }

    private void quitarDelCarrito() {
        int fila = tablaCarrito.getSelectedRow();
        if (fila >= 0) {
            carrito.remove(fila);
            nombresCarrito.remove(fila);
            actualizarVistaCarrito();
        }
    }

    private void actualizarVistaCarrito() {
        modeloCarrito.setRowCount(0);
        for (int i = 0; i < carrito.size(); i++) {
            DetallesFactura d = carrito.get(i);
            double importe = d.getPrecioUnitario() * d.getCantidad();
            modeloCarrito.addRow(new Object[]{
                    nombresCarrito.get(i),
                    d.getCantidad(),
                    String.format("$%.2f", d.getPrecioUnitario()),
                    String.format("$%.2f", importe)
            });
        }

        double sub = ventaController.calcularSubtotal(carrito);
        double tot = ventaController.calcularTotal(sub);
        double iva = tot - sub;

        lblSubtotal.setText(String.format("Subtotal: $%.2f", sub));
        lblIva.setText(String.format("IVA (16%%): $%.2f", iva));
        lblTotal.setText(String.format("TOTAL: $%.2f", tot));
    }

    private void cobrarVenta() {
        try {
            if (carrito.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El carrito está vacío.");
                return;
            }

            String ticket = ventaController.procesarVenta(usuarioActual.getIdUsuario(), carrito, nombresCarrito);

            JTextArea areaTicket = new JTextArea(ticket);
            areaTicket.setEditable(false);
            areaTicket.setFont(new Font("Monospaced", Font.PLAIN, 13));
            JOptionPane.showMessageDialog(this, new JScrollPane(areaTicket), "Venta Exitosa", JOptionPane.INFORMATION_MESSAGE);

            carrito.clear();
            nombresCarrito.clear();
            actualizarVistaCarrito();
            cargarCatalogo();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al procesar venta: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}