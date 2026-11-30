import Database.Connection;

public class Main {
    public static void main(String[] args) {
        if (Connection.getInstance().getConnection() != null) {
            System.out.println("Conectado a MySQL al 100%");
        }
    }
}