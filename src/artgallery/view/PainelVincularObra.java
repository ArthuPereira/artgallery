package artgallery.view;

import artgallery.ArtGallery;
import artgallery.exception.ObraJaVinculadaAExposicaoException;
import artgallery.exception.ObraNaoEncontradaException;
import artgallery.model.Exposicao;
import artgallery.model.Obra;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Vector;

public class PainelVincularObra extends JPanel {

    private final ArtGallery app;

    private JComboBox<String> cbExposicoes;

    private JTextField txtBusca;
    private JButton btnFiltrar;
    private JButton btnLimpar;

    private JTable tabelaObrasDisponiveis;
    private DefaultTableModel modeloTabela;

    private JButton btnAdicionarAExposicao;

    public PainelVincularObra(ArtGallery app) {
        this.app = app;
        setLayout(new BorderLayout());

        initComponentes();
        configurarEventos();
        atualizarComboExposicoes();
        listarTodasObras();
    }

    private void initComponentes() {
        JPanel pSuperiorGlobal = new JPanel(new GridLayout(2, 1));

        // caixinha de selecionar exposição
        JPanel pSelecaoExposicao = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pSelecaoExposicao.setBorder(BorderFactory.createTitledBorder("Seleção"));
        pSelecaoExposicao.add(new JLabel("Selecionar exposição:"));
        cbExposicoes = new JComboBox<>();
        pSelecaoExposicao.add(cbExposicoes);

        // seção de filtro da obra
        JPanel pFiltroObra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pFiltroObra.add(new JLabel("Buscar Obra (Título/Autor):"));
        txtBusca = new JTextField(20);
        pFiltroObra.add(txtBusca);
        btnFiltrar = new JButton("Filtrar");
        btnLimpar = new JButton("Ver Todas");
        pFiltroObra.add(btnFiltrar);
        pFiltroObra.add(btnLimpar);

        pSuperiorGlobal.add(pSelecaoExposicao);
        pSuperiorGlobal.add(pFiltroObra);
        add(pSuperiorGlobal, BorderLayout.NORTH);

        // painel central
        String[] colunas = {"Título", "Autor", "Tipo de Obra"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaObrasDisponiveis = new JTable(modeloTabela);
        tabelaObrasDisponiveis.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabelaObrasDisponiveis), BorderLayout.CENTER);

        // rodapé com botão de vincular
        JPanel pInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pInferior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        btnAdicionarAExposicao = new JButton("adicionar a exposição");
        pInferior.add(btnAdicionarAExposicao);
        add(pInferior, BorderLayout.SOUTH);
    }

    private void configurarEventos() {
        btnFiltrar.addActionListener(e -> {
            String termo = txtBusca.getText().trim();
            if (termo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Digite algo para filtrar.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Vector<Obra> filtradas = new Vector<>();
            Obra porTitulo = app.buscarObra(termo);

            if (porTitulo != null && porTitulo.isAtiva()) {
                filtradas.add(porTitulo);
            } else {
                filtradas = app.buscarPorAutor(termo);
            }

            atualizarTabela(filtradas);
        });

        // limpar filtros
        btnLimpar.addActionListener(e -> {
            txtBusca.setText("");
            listarTodasObras();
        });

        // ação de Vincular a obra a exposição
        btnAdicionarAExposicao.addActionListener(e -> {
            String nomeExposicao = (String) cbExposicoes.getSelectedItem();
            int linhaSelecionada = tabelaObrasDisponiveis.getSelectedRow();

            if (nomeExposicao == null || nomeExposicao.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione uma exposição válida primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (linhaSelecionada == -1) {
                JOptionPane.showMessageDialog(this, "Selecione uma obra na tabela abaixo para vincular.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // captura o título da da linha selecionada
            String tituloObra = (String) modeloTabela.getValueAt(linhaSelecionada, 0);

            try {
                app.vincularObraAExposicao(tituloObra, nomeExposicao);

                JOptionPane.showMessageDialog(this, "Obra '" + tituloObra + "' vinculada com sucesso à exposição '" + nomeExposicao + "'!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            } catch (ObraNaoEncontradaException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro de Vínculo", JOptionPane.ERROR_MESSAGE);
            } catch (ObraJaVinculadaAExposicaoException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Problemas ao vincular", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ocorreu um erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    // atualiza a lista de exposições na seleção
    public void atualizarComboExposicoes() {
        cbExposicoes.removeAllItems();
        Vector<Exposicao> exposicoes = app.listarExposicoes();
        for (Exposicao exp : exposicoes) {
            cbExposicoes.addItem(exp.getNome());
        }
    }

    private void listarTodasObras() {
        atualizarTabela(app.listarObras());
    }

    private void atualizarTabela(Vector<Obra> obras) {
        modeloTabela.setRowCount(0);
        for (Obra o : obras) {
            String tipoStr = "Desconhecido";
            if (o instanceof artgallery.model.PinturaDigital) tipoStr = "Pintura Digital";
            else if (o instanceof artgallery.model.Modelagem3D) tipoStr = "Modelagem 3D";
            else if (o instanceof artgallery.model.ArteGenerativa) tipoStr = "Arte Generativa";

            Object[] linha = {o.getTitulo(), o.getAutor(), tipoStr};
            modeloTabela.addRow(linha);
        }
    }

}
