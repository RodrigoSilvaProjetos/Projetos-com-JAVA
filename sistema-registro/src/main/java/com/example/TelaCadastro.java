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
            JOptionPane.showMessageDialog(this, "Erro ao conectar no banco:\n" + ex.getMessage(), "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
        }
    }
}
