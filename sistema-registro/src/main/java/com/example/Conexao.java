package com.example;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Conexao {
    private static final String URL = "jdbc:postgresql://localhost:5432/cadastro_db";
    private static final String USUARIO = "postgres";

    public static Connection conectar() throws SQLException {
        Properties props = new Properties();

        try (InputStream is = Conexao.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (is == null) {
                throw new SQLException("Arquivo db.properties não encontrado na pasta src/main/resources!");
            }
            props.load(is);
            String senha = props.getProperty("db.senha");
            return DriverManager.getConnection(URL, USUARIO, senha);
        } catch (IOException e) {
            throw new SQLException("Erro ao ler o arquivo db.properties: " + e.getMessage(), e);
        }
    }
}
