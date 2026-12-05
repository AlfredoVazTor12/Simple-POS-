package View;

import Controller.InventarioController;
import Controller.VentaController;
import Model.Factura;
import Model.Producto;
import Model.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminView extends JFrame {

    private final Usuario adminActual;
    private final InventarioController inventarioController;
    private final VentaController ventaController;

    // Componentes Inventario
    private final DefaultTableModel modeloInventario;
    private final JTable tablaInventario;
    private final JTextField txtTitulo = new JTextField(14);
    private final JTextField txtPlataforma = new JTextField(10);
    private final JTextField txtDesarrollador = new JTextField(12);
    private final JTextField txtStock = new JTextField(6);
    private final JTextField txtPrecio = new JTextField(8);
    private int idSeleccionado = -1;

    // Componentes Reportes
    private final DefaultTableModel modeloReportes;
    private final JTable tablaReportes;
    private final JTextField txtFechaInicio = new JTextField(10);
    private final JTextField txtFechaFin = new JTextField(10);
    private final JLabel lblTotalReportes = new JLabel("Total vendido en el periodo: $0.00");

    public AdminView(Usuario admin) {
        this.adminActual = admin;
        this.inventarioController = new InventarioController();
        this.ventaController = new VentaController();

        setTitle("Panel Administrador - " + admin.getUsuario());
        setSize(950, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Barra superior
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        topPanel.add(new JLabel("Administración - Tienda de Videojuegos"), BorderLayout.WEST);

        JPanel botonesTop = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnIrCaja = new JButton("Ir a Caja POS");
        btnIrCaja.addActionListener(e -> {
            dispose();
            new POSView(adminActual).setVisible(true);
        });
        JButton btnSalir = new JButton("Cerrar Sesión");
        btnSalir.addActionListener(e -> {
            dispose();
            new LoginView().setVisible(true);
        });
        botonesTop.add(btnIrCaja);
        botonesTop.add(btnSalir);
        topPanel.add(botonesTop, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        // ==================== PESTAÑA 1: INVENTARIO ====================
        JPanel panelInv = new JPanel(new BorderLayout(8, 8));
        panelInv.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloInventario = new DefaultTableModel(new String[]{"ID", "Título", "Plataforma", "Desarrollador", "Stock", "Precio"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaInventario = new JTable(modeloInventario);
        tablaInventario.getSelectionModel().addListSelectionListener(e -> cargarFilaSeleccionada());
        panelInv.add(new JScrollPane(tablaInventario), BorderLayout.CENTER);

        JPanel panelForm = new JPanel(new GridLayout(2, 1, 5, 5));
        JPanel campos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        campos.add(new JLabel("Título:")); campos.add(txtTitulo);
        campos.add(new JLabel("Plataforma:")); campos.add(txtPlataforma);
        campos.add(new JLabel("Desarrollador:")); campos.add(txtDesarrollador);
        campos.add(new JLabel("Stock:")); campos.add(txtStock);
        campos.add(new JLabel("Precio:")); campos.add(txtPrecio);

        JPanel botonesCrud = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnNuevo = new JButton("Agregar");
        btnNuevo.addActionListener(e -> agregarProducto());
        JButton btnEditar = new JButton("Actualizar");
        btnEditar.addActionListener(e -> actualizarProducto());
        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.addActionListener(e -> eliminarProducto());
        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        botonesCrud.add(btnNuevo);
        botonesCrud.add(btnEditar);
        botonesCrud.add(btnEliminar);
        botonesCrud.add(btnLimpiar);

        panelForm.add(campos);
        panelForm.add(botonesCrud);
        panelInv.add(panelForm, BorderLayout.SOUTH);

        tabs.addTab("Gestión de Inventario", panelInv);

        // ==================== PESTAÑA 2: REPORTES ====================
        JPanel panelRep = new JPanel(new BorderLayout(8, 8));
        panelRep.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel filtroFechas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtroFechas.add(new JLabel("Desde (YYYY-MM-DD):"));
        filtroFechas.add(txtFechaInicio);
        filtroFechas.add(new JLabel("Hasta (YYYY-MM-DD):"));
        filtroFechas.add(txtFechaFin);
        JButton btnBuscarVentas = new JButton("Filtrar Ventas");
        btnBuscarVentas.addActionListener(e -> buscarVentas());
        filtroFechas.add(btnBuscarVentas);
        panelRep.add(filtroFechas, BorderLayout.NORTH);

        modeloReportes = new DefaultTableModel(new String[]{"Folio Factura", "Fecha", "ID Usuario", "Monto Total"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaReportes = new JTable(modeloReportes);
        panelRep.add(new JScrollPane(tablaReportes), BorderLayout.CENTER);

        JPanel pieReportes = new JPanel(new BorderLayout());
        lblTotalReportes.setFont(new Font("SansSerif", Font.BOLD, 14));
        pieReportes.add(lblTotalReportes, BorderLayout.WEST);

        JButton btnVerDetalles = new JButton("Ver Detalles de Venta");
        btnVerDetalles.addActionListener(e -> verDetallesVenta());
        pieReportes.add(btnVerDetalles, BorderLayout.EAST);

        panelRep.add(pieReportes, BorderLayout.SOUTH);

        tabs.addTab("Reporte de Ventas", panelRep);

        add(tabs, BorderLayout.CENTER);

        cargarTablaInventario();
        buscarVentas();
    }

    private void cargarTablaInventario() {
        try {
            List<Producto> productos = inventarioController.obtenerProductos();
            modeloInventario.setRowCount(0);
            for (Producto p : productos) {
                modeloInventario.addRow(new Object[]{
                        p.getIdProducto(), p.getTitulo(), p.getPlataforma(), p.getDesarrollador(), p.getStock(), p.getPrecio()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar inventario: " + ex.getMessage());
        }
    }

    private void cargarFilaSeleccionada() {
        int fila = tablaInventario.getSelectedRow();
        if (fila >= 0) {
            idSeleccionado = Integer.parseInt(modeloInventario.getValueAt(fila, 0).toString());
            txtTitulo.setText(modeloInventario.getValueAt(fila, 1).toString());
            txtPlataforma.setText(modeloInventario.getValueAt(fila, 2).toString());
            txtDesarrollador.setText(modeloInventario.getValueAt(fila, 3).toString());
            txtStock.setText(modeloInventario.getValueAt(fila, 4).toString());
            txtPrecio.setText(modeloInventario.getValueAt(fila, 5).toString());
        }
    }

    private void agregarProducto() {
        try {
            inventarioController.registrarProducto(
                    txtTitulo.getText(),
                    txtPlataforma.getText(),
                    txtDesarrollador.getText(),
                    Integer.parseInt(txtStock.getText().trim()),
                    Double.parseDouble(txtPrecio.getText().trim())
            );
            limpiarFormulario();
            cargarTablaInventario();
            JOptionPane.showMessageDialog(this, "Videojuego agregado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void actualizarProducto() {
        try {
            inventarioController.modificarProducto(
                    idSeleccionado,
                    txtTitulo.getText(),
                    txtPlataforma.getText(),
                    txtDesarrollador.getText(),
                    Integer.parseInt(txtStock.getText().trim()),
                    Double.parseDouble(txtPrecio.getText().trim())
            );
            limpiarFormulario();
            cargarTablaInventario();
            JOptionPane.showMessageDialog(this, "Videojuego actualizado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void eliminarProducto() {
        try {
            inventarioController.borrarProducto(idSeleccionado);
            limpiarFormulario();
            cargarTablaInventario();
            JOptionPane.showMessageDialog(this, "Videojuego eliminado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void limpiarFormulario() {
        idSeleccionado = -1;
        txtTitulo.setText("");
        txtPlataforma.setText("");
        txtDesarrollador.setText("");
        txtStock.setText("");
        txtPrecio.setText("");
        tablaInventario.clearSelection();
    }

    private void buscarVentas() {
        try {
            List<Factura> facturas = ventaController.obtenerVentasPorRango(txtFechaInicio.getText(), txtFechaFin.getText());
            modeloReportes.setRowCount(0);
            double suma = 0;
            for (Factura f : facturas) {
                modeloReportes.addRow(new Object[]{
                        f.getIdFactura(), f.getFecha(), f.getIdUsuario(), String.format("$%.2f", f.getMontoTotal())
                });
                suma += f.getMontoTotal();
            }
            lblTotalReportes.setText(String.format("Total vendido en el periodo: $%.2f", suma));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Formato de fecha inválido (usa YYYY-MM-DD): " + ex.getMessage());
        }
    }

    private void verDetallesVenta() {
        int fila = tablaReportes.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una venta de la tabla.");
            return;
        }

        try {
            int idFactura = Integer.parseInt(modeloReportes.getValueAt(fila, 0).toString());
            String detalleTexto = ventaController.obtenerDetallesVenta(idFactura);

            JTextArea area = new JTextArea(detalleTexto);
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 13));
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Detalles de la Venta", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al consultar detalles: " + ex.getMessage());
        }
    }
}