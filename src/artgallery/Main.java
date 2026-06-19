package artgallery;

import artgallery.repository.IRepositorioExposicoes;
import artgallery.repository.IRepositorioObra;
import artgallery.repository.RepositorioExposicao;
import artgallery.repository.RepositorioObra;
import artgallery.view.JanelaPrincipal;

import javax.swing.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/art_gallery";
        String usuario = "art_gallery_user";
        String senha = "art_gallery_password";

        try {
            Connection conexao = DriverManager.getConnection(url, usuario, senha);
            System.out.println("Conexão com o banco de dados estabelecida com sucesso!");

            IRepositorioObra repoObra = new RepositorioObra(conexao);
            IRepositorioExposicoes repoExposicoes = new RepositorioExposicao(conexao);

            ArtGallery app = new ArtGallery(repoObra, repoExposicoes);

            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {}

                JanelaPrincipal janela = new JanelaPrincipal(app);
                janela.setVisible(true);
            });

        } catch (SQLException e) {
            System.err.println("Falha ao conectar no banco de dados: " + e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "Não foi possível conectar ao banco de dados.\nCertifique-se de que o servidor está ativo.\nErro: " + e.getMessage(),
                    "Erro Crítico de Inicialização",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}