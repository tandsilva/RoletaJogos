package FrontEnd;

import BackEnd.BackendFacade;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Main {
    private static FrontEndScraper scraper;
    private static BackendFacade backend;

    public static void main(String[] args) {
        scraper = new FrontEndScraper();
        backend = new BackendFacade();

        SwingUtilities.invokeLater(() -> createAndShowGUI());
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Estatísticas de Times");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 600);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        // ========== SEÇÃO 1: BUSCA INDIVIDUAL (JÁ EXISTENTE) ==========
        JPanel section1 = new JPanel(new BorderLayout());
        section1.setBorder(BorderFactory.createTitledBorder("📊 Buscar Estatísticas de um Time"));

        JTextField teamField = new JTextField(20);
        JButton searchButton = new JButton("Buscar Estatísticas");
        JTextArea resultArea = new JTextArea(8, 50);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane scrollPane = new JScrollPane(resultArea);

        JPanel inputPanel = new JPanel();
        inputPanel.add(new JLabel("Nome do Time:"));
        inputPanel.add(teamField);
        inputPanel.add(searchButton);

        section1.add(inputPanel, BorderLayout.NORTH);
        section1.add(scrollPane, BorderLayout.CENTER);

        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String team = teamField.getText().trim();
                if (!team.isEmpty()) {
                    resultArea.setText("Buscando estatísticas...");
                    String result = backend.processToString(scraper.coletarResultados(team));
                    resultArea.setText(result.isEmpty() ? "Nenhuma estatística encontrada." : result);
                } else {
                    resultArea.setText("Por favor, digite o nome do time.");
                }
            }
        });

        // ========== SEÇÃO 2: COMPARAÇÃO DE TIMES (NOVA) ==========
        JPanel section2 = new JPanel(new BorderLayout());
        section2.setBorder(BorderFactory.createTitledBorder("⚽ Comparar Dois Times"));

        JTextField team1Field = new JTextField(12);
        JTextField team2Field = new JTextField(12);
        JButton compareButton = new JButton("Comparar Times");
        JTextArea compareResultArea = new JTextArea(10, 50);
        compareResultArea.setEditable(false);
        compareResultArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane compareScrollPane = new JScrollPane(compareResultArea);

        JPanel compareInputPanel = new JPanel();
        compareInputPanel.add(new JLabel("Time 1:"));
        compareInputPanel.add(team1Field);
        compareInputPanel.add(new JLabel("  VS  "));
        compareInputPanel.add(new JLabel("Time 2:"));
        compareInputPanel.add(team2Field);
        compareInputPanel.add(compareButton);

        section2.add(compareInputPanel, BorderLayout.NORTH);
        section2.add(compareScrollPane, BorderLayout.CENTER);

        compareButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String team1 = team1Field.getText().trim();
                String team2 = team2Field.getText().trim();

                if (team1.isEmpty() || team2.isEmpty()) {
                    compareResultArea.setText("Por favor, digite os nomes dos dois times.");
                    return;
                }

                compareResultArea.setText("Comparando " + team1 + " vs " + team2 + "...");
                String result = backend.compareTeams(
                    scraper.coletarResultados(team1), 
                    scraper.coletarResultados(team2), 
                    team1, 
                    team2
                );
                compareResultArea.setText(result.isEmpty() ? "Não foi possível comparar." : result);
            }
        });

        // Adiciona as duas seções ao painel principal
        mainPanel.add(section1);
        mainPanel.add(section2);

        frame.add(new JScrollPane(mainPanel));
        frame.setVisible(true);
    }
}