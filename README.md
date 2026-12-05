# Projetos-com-JAVA
projetos em JAVA 
================================================================================
SISTEMA DE CADASTRO DE PESSOAS (JAVA SWING + POSTGRESQL + MAVEN)
================================================================================

1. CONFIGURACAO DO BANCO DE DADOS (POSTGRESQL)
--------------------------------------------------------------------------------
Execute os comandos SQL abaixo no pgAdmin (Query Tool) ou psql:

CREATE DATABASE cadastro_db;

-- Conecte-se ao banco 'cadastro_db' e execute:
CREATE TABLE pessoas (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE
);


2. ESTRUTURA DE PASTAS (INTELLIJ IDEA / MAVEN)
--------------------------------------------------------------------------------
sistema-registro/
|-- pom.xml
`-- src/
    `-- main/
        |-- java/
        |   `-- com/
        |       `-- example/
        |           |-- Conexao.java
        |           |-- Pessoa.java
        |           |-- PessoaDAO.java
        |           |-- TelaCadastro.java
        |           `-- Main.java
        `-- resources/
            `-- db.properties


3. ARQUIVO DE DEPENDENCIAS (pom.xml)
--------------------------------------------------------------------------------
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>org.example</groupId>
    <artifactId>sistema-registro</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <version>42.7.4</version>
        </dependency>
    </dependencies>
</project>


4. ARQUIVO DE SENHA (src/main/resources/db.properties)
--------------------------------------------------------------------------------
db.senha=789324


5. CODIGO-FONTE JAVA (src/main/java/com/example/)
--------------------------------------------------------------------------------

--- A. Conexao.java ---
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
                throw new SQLException("Arquivo db.properties nao encontrado na pasta src/main/resources!");
            }
            props.load(is);
            String senha = props.getProperty("db.senha");
            return DriverManager.getConnection(URL, USUARIO, senha);
        } catch (IOException e) {
            throw new SQLException("Erro ao ler o arquivo db.properties: " + e.getMessage(), e);
        }
    }
}


--- B. Pessoa.java ---
package com.example;

public class Pessoa {
    private int id;
    private String nome;
    private String email;

    public Pessoa(String nome, String email) {
        this.nome = nome;
        this.email = email;
    }

    public Pessoa(int id, String nome, String email) {
        this.id = id;
        this.nome = nome;
        this.email = email;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
}


--- C. PessoaDAO.java ---
package com.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PessoaDAO {

    public void cadastrar(Pessoa pessoa) throws SQLException {
        String sql = "INSERT INTO pessoas (nome, email) VALUES (?, ?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pessoa.getNome());
            stmt.setString(2, pessoa.getEmail());
            stmt.executeUpdate();
        }
    }

    public List<Pessoa> listar() throws SQLException {
        List<Pessoa> lista = new ArrayList<>();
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


--- D. TelaCadastro.java ---
package com.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class TelaCadastro extends JFrame {

    private JTextField txtNome;
    private JTextField txtEmail;
    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private PessoaDAO dao;

    public TelaCadastro() {
        dao = new PessoaDAO();

        setTitle("Sistema de Cadastro de Pessoas");
        setSize(550, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel painelPrincipal = new JPanel(new BorderLayout(10, 10));
        painelPrincipal.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel painelForm = new JPanel(new GridLayout(3, 2, 8, 8));

        painelForm.add(new JLabel("Nome completo:"));
        txtNome = new JTextField();
        painelForm.add(txtNome);

        painelForm.add(new JLabel("E-mail:"));
        txtEmail = new JTextField();
        painelForm.add(txtEmail);

        JButton btnAtualizar = new JButton("Atualizar Lista");
        JButton btnSalvar = new JButton("Cadastrar Pessoa");
        btnSalvar.setFont(new Font("Segoe UI", Font.BOLD, 12));

        painelForm.add(btnAtualizar);
        painelForm.add(btnSalvar);

        painelPrincipal.add(painelForm, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(new Object[]{"ID", "Nome", "E-mail"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabela = new JTable(modeloTabela);
        tabela.getColumnModel().getColumn(0).setMaxWidth(50);
        JScrollPane scrollTabela = new JScrollPane(tabela);

        painelPrincipal.add(scrollTabela, BorderLayout.CENTER);
        add(painelPrincipal);

        btnSalvar.addActionListener(e -> salvarPessoa());
        btnAtualizar.addActionListener(e -> carregarTabela());

        carregarTabela();
    }

    private void salvarPessoa() {
        String nome = txtNome.getText().trim();
        String email = txtEmail.getText().trim();

        if (nome.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            dao.cadastrar(new Pessoa(nome, email));
            JOptionPane.showMessageDialog(this, "Pessoa cadastrada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            txtNome.setText("");
            txtEmail.setText("");
            txtNome.requestFocus();
            carregarTabela();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar no banco:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        try {
            List<Pessoa> pessoas = dao.listar();
            for (Pessoa p : pessoas) {
                modeloTabela.addRow(new Object[]{p.getId(), p.getNome(), p.getEmail()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao conectar no banco:\n" + ex.getMessage(), "Erro de Conexao", JOptionPane.ERROR_MESSAGE);
        }
    }
}


--- E. Main.java ---
package com.example;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            TelaCadastro tela = new TelaCadastro();
            tela.setVisible(true);
        });
    }
}


6. COMO EXECUTAR NO INTELLIJ IDEA
--------------------------------------------------------------------------------
1. Certifique-se de que o servico do PostgreSQL esta ativo na porta 5432.
2. Abra o arquivo pom.xml e clique no icone "Load Maven Changes" (Ctrl + Shift + O).
3. Abra o arquivo Main.java e execute (Shift + F10).
================================================================================
