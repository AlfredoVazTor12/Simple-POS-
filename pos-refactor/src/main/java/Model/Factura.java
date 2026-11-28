package Model;

public class Factura {
    private int idFactura;
    private String fecha;
    private int idUsuario;
    private double montoTotal;

    public Factura(int idFactura, String fecha, int idUsuario, double montoTotal) {
        this.idFactura = idFactura;
        this.fecha = fecha;
        this.idUsuario = idUsuario;
        this.montoTotal = montoTotal;
    }

    public int getIdFactura() {
        return idFactura;
    }

    public void setIdFactura(int idFactura) {
        this.idFactura = idFactura;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public double getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(double montoTotal) {
        this.montoTotal = montoTotal;
    }
}
