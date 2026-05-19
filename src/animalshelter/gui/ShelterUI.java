package animalshelter.gui;

import animalshelter.model.AnimalStatus;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ShelterUI extends JFrame {

    private final JLabel totalAnimalsLabel;
    private final JLabel availableAnimalsLabel;
    private final JLabel adoptedAnimalsLabel;
    private final JLabel adoptionRequestsLabel;
    private final JLabel successfulAdoptionsLabel;
    private final JLabel rejectedAdoptionsLabel;
    private final JLabel alertLabel;
    private final JLabel feedActionsLabel;
    private final JLabel playActionsLabel;
    private final JLabel treatmentActionsLabel;
    private final JLabel randomEventsLabel;
    private final JLabel scenarioLabel;
    private final JLabel legendLabel;

    private final DefaultTableModel tableModel;
    private final JTextArea eventLogArea;

    public ShelterUI() {
        setTitle("Animal Shelter Management Dashboard");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        alertLabel = new JLabel("No alerts", SwingConstants.CENTER);
        alertLabel.setFont(new Font("Arial", Font.BOLD, 15));
        alertLabel.setOpaque(true);
        alertLabel.setBackground(new Color(255, 245, 245));
        alertLabel.setForeground(new Color(180, 40, 40));
        alertLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        legendLabel = new JLabel(
                "Legend: ADOPTED = green   |   WARNING = orange   |   CRITICAL = red",
                SwingConstants.CENTER
        );
        legendLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        legendLabel.setForeground(new Color(80, 80, 80));
        legendLabel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(alertLabel, BorderLayout.NORTH);
        topPanel.add(legendLabel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(11, 1, 8, 8));
        statsPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                "Shelter Statistics"
        ));

        totalAnimalsLabel = new JLabel("Total animals: 0");
        availableAnimalsLabel = new JLabel("Available animals: 0");
        adoptedAnimalsLabel = new JLabel("Adopted animals: 0");
        adoptionRequestsLabel = new JLabel("Adoption requests: 0");
        successfulAdoptionsLabel = new JLabel("Successful adoptions: 0");
        rejectedAdoptionsLabel = new JLabel("Rejected adoptions: 0");
        feedActionsLabel = new JLabel("Feed actions: 0");
        playActionsLabel = new JLabel("Play actions: 0");
        treatmentActionsLabel = new JLabel("Treatment actions: 0");
        randomEventsLabel = new JLabel("Random events: 0");
        scenarioLabel = new JLabel("Scenario: NORMAL", SwingConstants.CENTER);
        scenarioLabel.setOpaque(true);
        scenarioLabel.setBackground(new Color(220, 245, 220));
        scenarioLabel.setForeground(new Color(40, 100, 40));
        scenarioLabel.setFont(new Font("Arial", Font.BOLD, 13));
        scenarioLabel.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        statsPanel.add(scenarioLabel);
        statsPanel.add(totalAnimalsLabel);
        statsPanel.add(availableAnimalsLabel);
        statsPanel.add(adoptedAnimalsLabel);
        statsPanel.add(adoptionRequestsLabel);
        statsPanel.add(successfulAdoptionsLabel);
        statsPanel.add(rejectedAdoptionsLabel);
        statsPanel.add(feedActionsLabel);
        statsPanel.add(playActionsLabel);
        statsPanel.add(treatmentActionsLabel);
        statsPanel.add(randomEventsLabel);

        add(statsPanel, BorderLayout.WEST);

        String[] columns = {"Agent", "Name", "Species", "Health", "Hunger", "Happiness", "Adopted", "Priority"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable animalTable = new JTable(tableModel);
        AnimalTableCellRenderer renderer = new AnimalTableCellRenderer();

        animalTable.setShowGrid(true);
        animalTable.setGridColor(new Color(230, 230, 230));
        animalTable.getTableHeader().setBackground(new Color(245, 245, 245));

        ProgressBarRenderer progressRenderer = new ProgressBarRenderer();

        for (int i = 0; i < animalTable.getColumnCount(); i++) {
            if (i == 3 || i == 4 || i == 5) {
                animalTable.getColumnModel().getColumn(i).setCellRenderer(progressRenderer);
            } else {
                animalTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
            }
        }

        animalTable.setRowHeight(28);
        animalTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        animalTable.setFont(new Font("Arial", Font.PLAIN, 13));

        JScrollPane tableScrollPane = new JScrollPane(animalTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                "Animal Status Table"
        ));

        eventLogArea = new JTextArea();
        eventLogArea.setEditable(false);
        eventLogArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        eventLogArea.setBackground(new Color(250, 250, 250));
        eventLogArea.setForeground(new Color(40, 40, 40));
        eventLogArea.setMargin(new Insets(8, 8, 8, 8));
        eventLogArea.setLineWrap(true);
        eventLogArea.setWrapStyleWord(true);

        JScrollPane logScrollPane = new JScrollPane(eventLogArea);
        logScrollPane.setPreferredSize(new Dimension(1000, 180));
        logScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                "Event Log"
        ));

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(tableScrollPane, BorderLayout.CENTER);
        centerPanel.add(logScrollPane, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);
    }

    public void updateStats(int total, int available, int adopted, int requests, int successful, int rejected,
                            int feed, int play, int treat, int random) {
        totalAnimalsLabel.setText("Total animals: " + total);
        availableAnimalsLabel.setText("Available animals: " + available);
        adoptedAnimalsLabel.setText("Adopted animals: " + adopted);
        adoptionRequestsLabel.setText("Adoption requests: " + requests);
        successfulAdoptionsLabel.setText("Successful adoptions: " + successful);
        rejectedAdoptionsLabel.setText("Rejected adoptions: " + rejected);
        feedActionsLabel.setText("Feed actions: " + feed);
        playActionsLabel.setText("Play actions: " + play);
        treatmentActionsLabel.setText("Treatment actions: " + treat);
        randomEventsLabel.setText("Random events: " + random);
    }

    public void updateAnimalTable(List<AnimalStatus> animals) {
        tableModel.setRowCount(0);

        for (AnimalStatus animal : animals) {
            tableModel.addRow(new Object[]{
                    animal.getAgentName(),
                    animal.getName(),
                    animal.getSpecies(),
                    animal.getHealth(),
                    animal.getHunger(),
                    animal.getHappiness(),
                    animal.isAdopted(),
                    animal.getPriority()
            });
        }
    }

    public void appendEvent(String event) {
        eventLogArea.append(event + "\n");
        eventLogArea.setCaretPosition(eventLogArea.getDocument().getLength());
    }

    public void updateAlerts(String alertText) {
        alertLabel.setText(alertText);

        if (alertText.contains("CRITICAL")) {
            alertLabel.setBackground(new Color(255, 220, 220));
            alertLabel.setForeground(new Color(170, 0, 0));
        } else if (alertText.contains("WARNING")) {
            alertLabel.setBackground(new Color(255, 240, 210));
            alertLabel.setForeground(new Color(160, 100, 0));
        } else {
            alertLabel.setBackground(new Color(230, 245, 230));
            alertLabel.setForeground(new Color(40, 120, 40));
        }
    }

    public void updateScenario(String scenario) {
        scenarioLabel.setText("Scenario: " + scenario);

        if ("EMERGENCY".equalsIgnoreCase(scenario)) {
            scenarioLabel.setBackground(new Color(255, 220, 220));
            scenarioLabel.setForeground(new Color(170, 0, 0));
        } else if ("BUSY".equalsIgnoreCase(scenario)) {
            scenarioLabel.setBackground(new Color(255, 240, 210));
            scenarioLabel.setForeground(new Color(160, 100, 0));
        } else {
            scenarioLabel.setBackground(new Color(220, 245, 220));
            scenarioLabel.setForeground(new Color(40, 100, 40));
        }
    }
}