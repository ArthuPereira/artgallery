package artgallery.view;

import artgallery.ArtGallery;
import javax.swing.*;
import java.awt.*;

public class JanelaPrincipal extends JFrame {

    private final ArtGallery app;

    public JanelaPrincipal(ArtGallery app) {
        this.app = app;

        setTitle("ArtGallery");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponentes();
    }

    private void initComponentes() {
        // cria o painel de abas
        JTabbedPane painelAbas = new JTabbedPane();

        JPanel painelCatalogo = new PainelCatalogo(app);
        JPanel painelCadastro = new PainelCadastroObra(app);
        JPanel painelExposicoes = new PainelExposicoes(app);
        PainelVincularObra painelVincular = new PainelVincularObra(app);

        // abas
        painelAbas.addTab("Catálogo & Busca", painelCatalogo);
        painelAbas.addTab("Cadastrar Obra", painelCadastro);
        painelAbas.addTab("Exposições", painelExposicoes);
        painelAbas.addTab("Vincular Arte", painelVincular);

        painelAbas.addChangeListener(e -> {
            if (painelAbas.getSelectedComponent() == painelVincular) {
                painelVincular.atualizarComboExposicoes();
            }
        });

        add(painelAbas, BorderLayout.CENTER);
    }
}