package artgallery.view;

import artgallery.ArtGallery;
import artgallery.exception.ModeloComZeroPoligonosException;
import artgallery.exception.ObraJaCadastradaException;
import artgallery.model.ArteGenerativa;
import artgallery.model.Modelagem3D;
import artgallery.model.Obra;
import artgallery.model.PinturaDigital;

import javax.swing.*;
import java.awt.*;

public class PainelCadastroObra extends JPanel {

    private final ArtGallery app;

    private JTextField txtTitulo;
    private JTextField txtAutor;
    private JComboBox<String> cbTipoObra;

    // Pintura Digital
    private JLabel lblResolucao;
    private JTextField txtResolucao;
    private JLabel lblSoftware;
    private JTextField txtSoftware;

    // Modelagem 3D
    private JLabel lblPoligonos;
    private JTextField txtPoligonos;
    private JLabel lblEngine;
    private JTextField txtEngine;

    // Arte Generativa
    private JLabel lblAlgoritmo;
    private JTextField txtAlgoritmo;
    private JLabel lblSeed;
    private JTextField txtSeed;

    private JButton btnSalvar;

    public PainelCadastroObra(ArtGallery app) {
        this.app = app;
        setLayout(new BorderLayout());

        initComponentes();
        configurarEventos();
        alternarCamposEspecificos();
    }

    private void initComponentes() {
        // cria o painel de formulário
        JPanel pForm = new JPanel(new GridBagLayout());
        pForm.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // campos comuns
        gbc.gridx = 0; gbc.gridy = 0;
        pForm.add(new JLabel("Título:"), gbc);
        gbc.gridx = 1; txtTitulo = new JTextField(20);
        pForm.add(txtTitulo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        pForm.add(new JLabel("Autor (Nome Artístico):"), gbc);
        gbc.gridx = 1; txtAutor = new JTextField(20);
        pForm.add(txtAutor, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        pForm.add(new JLabel("Tipo de Obra:"), gbc);
        gbc.gridx = 1;
        cbTipoObra = new JComboBox<>(new String[]{"Pintura Digital", "Modelagem 3D", "Arte Generativa"});
        pForm.add(cbTipoObra, gbc);

        // Pintura Digital
        gbc.gridx = 0; gbc.gridy = 3;
        lblResolucao = new JLabel("Resolução:");
        pForm.add(lblResolucao, gbc);
        gbc.gridx = 1; txtResolucao = new JTextField(20);
        pForm.add(txtResolucao, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        lblSoftware = new JLabel("Software Utilizado:");
        pForm.add(lblSoftware, gbc);
        gbc.gridx = 1; txtSoftware = new JTextField(20);
        pForm.add(txtSoftware, gbc);

        // Modelagem 3D
        gbc.gridx = 0; gbc.gridy = 5;
        lblPoligonos = new JLabel("Nº de Polígonos:");
        pForm.add(lblPoligonos, gbc);
        gbc.gridx = 1; txtPoligonos = new JTextField(20);
        pForm.add(txtPoligonos, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        lblEngine = new JLabel("Engine/Software:");
        pForm.add(lblEngine, gbc);
        gbc.gridx = 1; txtEngine = new JTextField(20);
        pForm.add(txtEngine, gbc);

        // Arte Generativa
        gbc.gridx = 0; gbc.gridy = 7;
        lblAlgoritmo = new JLabel("Algoritmo:");
        pForm.add(lblAlgoritmo, gbc);
        gbc.gridx = 1; txtAlgoritmo = new JTextField(20);
        pForm.add(txtAlgoritmo, gbc);

        gbc.gridx = 0; gbc.gridy = 8;
        lblSeed = new JLabel("Seed:");
        pForm.add(lblSeed, gbc);
        gbc.gridx = 1; txtSeed = new JTextField(20);
        pForm.add(txtSeed, gbc);

        add(new JScrollPane(pForm), BorderLayout.CENTER);

        // botão inferioe
        JPanel pBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnSalvar = new JButton("Cadastrar Obra");
        pBotoes.add(btnSalvar);
        add(pBotoes, BorderLayout.SOUTH);
    }

    private void configurarEventos() {
        // evento de mudanças dos campos por obra
        cbTipoObra.addActionListener(e -> alternarCamposEspecificos());

        // ação de cadastrar com botão
        btnSalvar.addActionListener(e -> executarCadastro());
    }

    private void alternarCamposEspecificos() {
        String tipoSelecionado = (String) cbTipoObra.getSelectedItem();

        // Reseta visibilidade de todos
        boolean ehPintura = "Pintura Digital".equals(tipoSelecionado);
        boolean eh3D = "Modelagem 3D".equals(tipoSelecionado);
        boolean ehGenerativa = "Arte Generativa".equals(tipoSelecionado);

        lblResolucao.setVisible(ehPintura); txtResolucao.setVisible(ehPintura);
        lblSoftware.setVisible(ehPintura);   txtSoftware.setVisible(ehPintura);

        lblPoligonos.setVisible(eh3D);     txtPoligonos.setVisible(eh3D);
        lblEngine.setVisible(eh3D);        txtEngine.setVisible(eh3D);

        lblAlgoritmo.setVisible(ehGenerativa); txtAlgoritmo.setVisible(ehGenerativa);
        lblSeed.setVisible(ehGenerativa);      txtSeed.setVisible(ehGenerativa);

        revalidate();
        repaint();
    }

    private void executarCadastro() {
        String titulo = txtTitulo.getText().trim();
        String autor = txtAutor.getText().trim();
        String tipoSelecionado = (String) cbTipoObra.getSelectedItem();

        if (titulo.isEmpty() || autor.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Título e Autor são obrigatórios.", "Erro de Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Obra novaObra = null;

        try {
            if ("Pintura Digital".equals(tipoSelecionado)) {
                String resolucao = txtResolucao.getText().trim();
                String software = txtSoftware.getText().trim();
                novaObra = new PinturaDigital(titulo, autor, resolucao, software);

            } else if ("Modelagem 3D".equals(tipoSelecionado)) {
                int poligonos = Integer.parseInt(txtPoligonos.getText().trim());
                String engine = txtEngine.getText().trim();
                novaObra = new Modelagem3D(titulo, autor, poligonos, engine);

            } else if ("Arte Generativa".equals(tipoSelecionado)) {
                String algoritmo = txtAlgoritmo.getText().trim();
                long seed = Long.parseLong(txtSeed.getText().trim());
                novaObra = new ArteGenerativa(titulo, autor, algoritmo, seed);
            }

            app.publicarObra(novaObra);

            JOptionPane.showMessageDialog(this, "Obra '" + titulo + "' cadastrada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparCampos();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Erro numérico nos campos específicos (Polígonos ou Seed inválidos).", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (ObraJaCadastradaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro de Cadastro", JOptionPane.ERROR_MESSAGE);
        } catch (ModeloComZeroPoligonosException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro na criação", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro inesperado: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCampos() {
        txtTitulo.setText("");
        txtAutor.setText("");
        txtResolucao.setText("");
        txtSoftware.setText("");
        txtPoligonos.setText("");
        txtEngine.setText("");
        txtAlgoritmo.setText("");
        txtSeed.setText("");
        cbTipoObra.setSelectedIndex(0);
    }

}
