package com.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PessoaDAO {

    public void cadastrar(com.example.Pessoa pessoa) throws SQLException {
        String sql = "INSERT INTO pessoas (nome, email) VALUES (?, ?)";

        try (Connection conn = com.example.Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pessoa.getNome());
            stmt.setString(2, pessoa.getEmail());
            stmt.executeUpdate();
        }
    }

    public List<com.example.Pessoa> listar() throws SQLException {
        List<com.example.Pessoa> lista = new ArrayList<>();
        String sql = "SELECT id, nome, email FROM pessoas ORDER BY id DESC";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(new Pessoa(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("email")
                ));
            }
        }
        return lista;
    }
}
