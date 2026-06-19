package artgallery.view;

import artgallery.ArtGallery;
import artgallery.exception.NotaInvalidaException;
import artgallery.exception.ObraNaoEncontradaException;
import artgallery.model.Avaliacao;
import artgallery.model.Obra;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Vector;

public class PainelCatalogo extends JPanel {

    private final ArtGallery app;

    private JTable tabelaObras;
    private DefaultTableModel modeloTabela;
    private JTextField txtBuscaAutor;
    private JButton btnBuscar;
    private JButton btnListarTodos;
    private JButton btnVerDetalhes;
    private JButton btnAvaliar;
    private JButton btnRemover;

    public PainelCatalogo(ArtGallery app) {
        this.app = app;
        setLayout(new BorderLayout());

        initComponentes();
        configurarEventos();
        atualizarTabela(app.listarObras());
    }

    private void initComponentes() {
        // campo de pesquisa
        JPanel pSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pSuperior.setBorder(BorderFactory.createTitledBorder("Consultas & Filtros"));

        pSuperior.add(new JLabel("Título/Autor:"));
        txtBuscaAutor = new JTextField(15);
        pSuperior.add(txtBuscaAutor);

        btnBuscar = new JButton("Buscar");
        btnListarTodos = new JButton("Limpar Filtro / Listar Todas");
        pSuperior.add(btnBuscar);
        pSuperior.add(btnListarTodos);

        add(pSuperior, BorderLayout.NORTH);

        // tabela de obras
        String[] colunas = {"Título", "Autor", "Média de Avaliações", "Status"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaObras = new JTable(modeloTabela);
        tabelaObras.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabelaObras), BorderLayout.CENTER);

        // botões de ações com a obra selecionada
        JPanel pInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pInferior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        btnVerDetalhes = new JButton("Ver Detalhes");
        btnAvaliar = new JButton("Adicionar Avaliação");
        btnRemover = new JButton("Remover/Desativar");

        pInferior.add(btnVerDetalhes);
        pInferior.add(btnAvaliar);
        pInferior.add(btnRemover);

        add(pInferior, BorderLayout.SOUTH);
    }

    private void configurarEventos() {
        // filtrar por título (exato) ou caso contrário, por autor
        btnBuscar.addActionListener(e -> {
            String termo = txtBuscaAutor.getText().trim();
            if (termo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Digite um título ou autor para buscar.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Vector<Obra> resultado = new Vector<>();
            Obra porTitulo = app.buscarObra(termo);

            if (porTitulo != null && porTitulo.isAtiva()) {
                resultado.add(porTitulo);
            } else {
                resultado = app.buscarPorAutor(termo);
            }

            if (resultado.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nenhuma obra ativa encontrada para: " + termo, "Sem resultados", JOptionPane.INFORMATION_MESSAGE);
            } else {
                atualizarTabela(resultado);
            }
        });

        btnListarTodos.addActionListener(e -> {
            txtBuscaAutor.setText("");
            atualizarTabela(app.listarObras());
        });

        btnVerDetalhes.addActionListener(e -> {
            Obra obraSelecionada = getObraSelecionada();
            if (obraSelecionada != null) {
                String detalhes = obraSelecionada.exibirDetalhes();

                JOptionPane.showMessageDialog(this, detalhes, "Detalhes da Obra: " + obraSelecionada.getTitulo(), JOptionPane.INFORMATION_MESSAGE);
            }
        });

        // avaliar obra
        btnAvaliar.addActionListener(e -> {
            Obra obraSelecionada = getObraSelecionada();
            if (obraSelecionada != null) {
                try {
                    // caixas de diálogo
                    String usuario = JOptionPane.showInputDialog(this, "Nome do Usuário/Curador:");
                    if (usuario == null || usuario.trim().isEmpty()) return;

                    String stringNota = JOptionPane.showInputDialog(this, "Nota para a obra (0 a 10):");
                    if (stringNota == null) return;
                    int nota = Integer.parseInt(stringNota.trim());

                    String comentario = JOptionPane.showInputDialog(this, "Escreva um comentário opcional:");

                    // salva a avaliação
                    Avaliacao novaAvaliacao = new Avaliacao(usuario.trim(), nota, comentario != null ? comentario.trim() : "");
                    app.avaliarObra(obraSelecionada.getTitulo(), novaAvaliacao);

                    JOptionPane.showMessageDialog(this, "Avaliação computada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                    atualizarTabela(app.listarObras());

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "A nota deve ser um número inteiro válido.", "Erro de Entrada", JOptionPane.ERROR_MESSAGE);
                } catch (NotaInvalidaException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro de Validação", JOptionPane.ERROR_MESSAGE);
                } catch (ObraNaoEncontradaException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnRemover.addActionListener(e -> {
            Obra obraSelecionada = getObraSelecionada();
            if (obraSelecionada != null) {
                int confirmacao = JOptionPane.showConfirmDialog(this,
                        "Tem certeza de que deseja desativar a obra '" + obraSelecionada.getTitulo() + "'?",
                        "Confirmar Remoção", JOptionPane.YES_NO_OPTION);

                if (confirmacao == JOptionPane.YES_OPTION) {
                    try {
                        app.removerObra(obraSelecionada.getTitulo());
                        JOptionPane.showMessageDialog(this, "Obra removida/desativada com sucesso.", "Sucesso", JOptionPane.INFORMATION_MESSAGE);

                        atualizarTabela(app.listarObras());
                    } catch (ObraNaoEncontradaException ex) {
                        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro ao Remover", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
    }

    // auxiliar para ler a lista de obras e reconstruir as linhas da tabela
    private void atualizarTabela(Vector<Obra> listaObras) {
        modeloTabela.setRowCount(0);
        for (Obra o : listaObras) {
            Object[] linha = {
                    o.getTitulo(),
                    o.getAutor(),
                    String.format("%.2f", o.mediaAvaliacoes()),
                    o.isAtiva() ? "Ativa" : "Inativa"
            };
            modeloTabela.addRow(linha);
        }
    }

    // auxiliar para capturar o objeto selecionado na linha da tabela
    private Obra getObraSelecionada() {
        int linhaSelecionada = tabelaObras.getSelectedRow();
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma obra na tabela para realizar esta operação.", "Nenhuma Obra Selecionada", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        String titulo = (String) modeloTabela.getValueAt(linhaSelecionada, 0);
        return app.buscarObra(titulo);
    }
}