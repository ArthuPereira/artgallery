package artgallery.view;

import artgallery.ArtGallery;
import artgallery.model.Exposicao;
import artgallery.model.Obra;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Vector;

public class PainelExposicoes extends JPanel {

    private final ArtGallery app;

    private JTextField txtNomeExposicao;
    private JButton btnCriarExposicao;
    private JButton btnRemoverObraDaExposicao;

    private JComboBox<String> cbExposicoes;
    private JTable tabelaObrasExpostas;
    private DefaultTableModel modeloTabela;

    public PainelExposicoes(ArtGallery app) {
        this.app = app;
        setLayout(new BorderLayout());

        initComponentes();
        configurarEventos();
        atualizarComboBoxExposicoes();
    }

    private void initComponentes() {
        // componente para criar exposição
        JPanel pCriar = new JPanel(new GridBagLayout());
        pCriar.setBorder(BorderFactory.createTitledBorder("Nova Exposição Temática"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        pCriar.add(new JLabel("Nome da Exposição:"), gbc);
        gbc.gridx = 1;
        txtNomeExposicao = new JTextField(20);
        pCriar.add(txtNomeExposicao, gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.LINE_END;
        btnCriarExposicao = new JButton("Criar Exposição");
        pCriar.add(btnCriarExposicao, gbc);

        // painel central
        JPanel pGerenciamento = new JPanel(new BorderLayout());
        pGerenciamento.setBorder(BorderFactory.createTitledBorder("Obras Integrantes"));

        // caixinha para selecionar exposição
        JPanel pSelecao = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pSelecao.add(new JLabel("Selecionar Exposição:"));
        cbExposicoes = new JComboBox<>();
        pSelecao.add(cbExposicoes);
        pGerenciamento.add(pSelecao, BorderLayout.NORTH);

        String[] colunas = {"Título", "Autor", "Tipo de Obra"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaObrasExpostas = new JTable(modeloTabela);
        pGerenciamento.add(new JScrollPane(tabelaObrasExpostas), BorderLayout.CENTER);

        // organização da grid de painéis
        JPanel pEsquerdaOuSuperior = new JPanel(new BorderLayout());
        pEsquerdaOuSuperior.add(pCriar, BorderLayout.NORTH);

        JPanel pInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pInferior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        btnRemoverObraDaExposicao = new JButton("Remover da exposição");

        pInferior.add(btnRemoverObraDaExposicao);

        add(pEsquerdaOuSuperior, BorderLayout.NORTH);
        add(pGerenciamento, BorderLayout.CENTER);
        add(pInferior, BorderLayout.SOUTH);
    }

    private void configurarEventos() {
        btnRemoverObraDaExposicao.addActionListener(e -> {
            String nomeExposicao = (String) cbExposicoes.getSelectedItem();
            int linhaSelecionada = tabelaObrasExpostas.getSelectedRow();

            if (linhaSelecionada == -1) {
                JOptionPane.showMessageDialog(this, "Selecione uma obra da lista abaixo para remover.");
                return;
            }

            String tituloObra = (String) modeloTabela.getValueAt(linhaSelecionada, 0);
            int conf = JOptionPane.showConfirmDialog(this, "Remover '" + tituloObra + "' desta exposição?");

            if (conf == JOptionPane.YES_OPTION) {
                try {
                    app.removerObraExposicao(nomeExposicao, tituloObra);
                    JOptionPane.showMessageDialog(this, "Obra removida da exposição.");
                    atualizarTabelaObras();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage());
                }
            }
        });

        btnCriarExposicao.addActionListener(e -> {
            String nome = txtNomeExposicao.getText().trim();

            if (nome.isEmpty()) {
                JOptionPane.showMessageDialog(this, "O nome da exposição é obrigatório.", "Erro", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                Exposicao novaExp = new Exposicao(nome);
                app.criarExposicao(novaExp);

                JOptionPane.showMessageDialog(this, "Exposição '" + nome + "' criada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                txtNomeExposicao.setText("");

                atualizarComboBoxExposicoes();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao cadastrar exposição: " + ex.getMessage(), "Erro de Cadastro", JOptionPane.ERROR_MESSAGE);
            }
        });

        // muda a lista de obras exibidas
        cbExposicoes.addActionListener(e -> atualizarTabelaObras());
    }

    // auxiliar para recarregar as exposições do banco de dados para a caixa de seleção
    private void atualizarComboBoxExposicoes() {
        cbExposicoes.removeActionListener(cbExposicoes.getActionListeners()[0]);

        cbExposicoes.removeAllItems();
        Vector<Exposicao> exposicoes = app.listarExposicoes();
        for (Exposicao exp : exposicoes) {
            cbExposicoes.addItem(exp.getNome());
        }

        cbExposicoes.addActionListener(e -> atualizarTabelaObras());

        atualizarTabelaObras();
    }

    // auxiliar para listar na tabela as obras que pertencem à exposição selecionada
    private void atualizarTabelaObras() {
        modeloTabela.setRowCount(0);
        String nomeExposicao = (String) cbExposicoes.getSelectedItem();

        if (nomeExposicao != null) {
            Vector<Obra> obras = app.obrasExpostas(nomeExposicao);
            for (Obra o : obras) {
                String tipoStr = "Desconhecido";
                if (o instanceof artgallery.model.PinturaDigital) tipoStr = "Pintura Digital";
                else if (o instanceof artgallery.model.Modelagem3D) tipoStr = "Modelagem 3D";
                else if (o instanceof artgallery.model.ArteGenerativa) tipoStr = "Arte Generativa";

                Object[] linha = {
                        o.getTitulo(),
                        o.getAutor(),
                        tipoStr
                };
                modeloTabela.addRow(linha);
            }
        }
    }

}
