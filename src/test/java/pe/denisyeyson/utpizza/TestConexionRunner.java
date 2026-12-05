package pe.denisyeyson.utpizza;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

@Component
public class TestConexionRunner implements CommandLineRunner {
    // Inyectamos el DataSource que Spring Boot configuró automáticamente con tu application.yml
    @Autowired
    private DataSource dataSource;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("==================================================");
        System.out.println("PROBANDO CONEXIÓN A SUPABASE DESDE SPRING BOOT...");

        try (Connection connection = dataSource.getConnection()) {
            if (connection != null && !connection.isClosed()) {
                System.out.println(" ¡CONEXIÓN EXITOSA!");
                System.out.println("Base de datos conectada: " + connection.getMetaData().getDatabaseProductName());
                System.out.println("Versión del producto: " + connection.getMetaData().getDatabaseProductVersion());
                System.out.println("URL de conexión: " + connection.getMetaData().getURL());
            } else {
                System.out.println(" La conexión devolvió un estado nulo o cerrado.");
            }
        } catch (Exception e) {
            System.err.println(" ERROR AL CONECTAR A SUPABASE:");
            e.printStackTrace();
        }
        System.out.println("==================================================");
    }
}
