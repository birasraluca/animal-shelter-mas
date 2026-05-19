package animalshelter.agents;

import animalshelter.gui.ShelterUI;
import animalshelter.model.AnimalStatus;
import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

import javax.swing.*;
import java.util.*;

public class ShelterManagerAgent extends Agent {

    private final Set<String> allAnimals = new LinkedHashSet<>();
    private final Set<String> adoptedAnimals = new HashSet<>();

    private int adoptionRequests = 0;
    private int successfulAdoptions = 0;
    private int rejectedAdoptions = 0;

    private final String[] volunteers = {"volunteer1", "volunteer2", "volunteer3", "volunteer4", "volunteer5"};
    private final String[] veterinarians = {"vet1", "vet2"};
    private int volunteerIndex = 0;
    private int vetIndex = 0;

    private int feedActions = 0;
    private int playActions = 0;
    private int treatmentActions = 0;
    private int randomEvents = 0;

    private String currentScenario = "NORMAL";

    private ShelterUI ui;

    @Override
    protected void setup() {
        logEvent(getLocalName() + ": Shelter Manager is ready.");

        Object[] args = getArguments();
        if (args != null && args.length > 0) {
            currentScenario = (String) args[0];

            for (int i = 1; i < args.length; i++) {
                allAnimals.add((String) args[i]);
            }
        }

        SwingUtilities.invokeLater(() -> {
            ui = new ShelterUI();
            ui.setVisible(true);
            ui.updateScenario(currentScenario);
            updateUIStats();
            updateAnimalTable();
        });

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();

                if (msg != null) {
                    String content = msg.getContent();

                    if (content.startsWith("log:")) {
                        String eventText = content.substring(4);

                        if (eventText.contains(" fed ") || eventText.contains("task: feed")) {
                            feedActions++;
                        } else if (eventText.contains(" played ") || eventText.contains("task: play")) {
                            playActions++;
                        } else if (eventText.contains(" treated ") || eventText.contains("task: treat")) {
                            treatmentActions++;
                        } else if (eventText.startsWith("Random event")) {
                            randomEvents++;
                        }

                        logEvent(eventText);
                    } else if (content.startsWith("adopt:")) {
                    adoptionRequests++;

                    String[] parts = content.split(":");
                    String animalName = parts[1];
                    String adopterPreference = parts.length >= 3 ? parts[2] : "UNKNOWN";
                    String adopterName = msg.getSender().getLocalName();

                    logEvent(getLocalName() + " received adoption request from "
                            + adopterName + " for " + animalName
                            + " (preference: " + adopterPreference + ")");

                        ACLMessage statusRequest = new ACLMessage(ACLMessage.REQUEST);
                        statusRequest.addReceiver(new AID(animalName, AID.ISLOCALNAME));
                        statusRequest.setContent("status");
                        send(statusRequest);

                        MessageTemplate statusTemplate = MessageTemplate.MatchSender(new AID(animalName, AID.ISLOCALNAME));
                        ACLMessage statusReply = blockingReceive(statusTemplate, 1000);

                        if (statusReply != null && "available".equalsIgnoreCase(statusReply.getContent())) {
                            logEvent(getLocalName() + ": " + animalName + " is available. Approving adoption.");

                            ACLMessage adoptMsg = new ACLMessage(ACLMessage.REQUEST);
                            adoptMsg.addReceiver(new AID(animalName, AID.ISLOCALNAME));
                            adoptMsg.setContent("adopt");
                            send(adoptMsg);

                            MessageTemplate adoptTemplate = MessageTemplate.MatchSender(new AID(animalName, AID.ISLOCALNAME));
                            ACLMessage adoptReply = blockingReceive(adoptTemplate, 1000);

                            ACLMessage resultToAdopter = new ACLMessage(ACLMessage.INFORM);
                            resultToAdopter.addReceiver(new AID(adopterName, AID.ISLOCALNAME));

                            if (adoptReply != null && "adoption-confirmed".equalsIgnoreCase(adoptReply.getContent())) {
                                adoptedAnimals.add(animalName);
                                successfulAdoptions++;
                                resultToAdopter.setContent("Adoption approved for " + animalName + "!");
                                logEvent("Adoption approved: " + animalName + " adopted by " + adopterName
                                        + " (preference: " + adopterPreference + ")");
                            } else {
                                rejectedAdoptions++;
                                resultToAdopter.setContent("Adoption failed for " + animalName + ".");
                                logEvent("Adoption failed for " + animalName + " requested by " + adopterName
                                        + " (preference: " + adopterPreference + ")");
                            }

                            send(resultToAdopter);
                            updateUIStats();
                            updateAnimalTable();

                        } else {
                            rejectedAdoptions++;

                            ACLMessage resultToAdopter = new ACLMessage(ACLMessage.INFORM);
                            resultToAdopter.addReceiver(new AID(adopterName, AID.ISLOCALNAME));
                            resultToAdopter.setContent("Adoption rejected. " + animalName + " is not available.");
                            logEvent("Adoption rejected: " + adopterName + " could not adopt " + animalName
                                    + " (preference: " + adopterPreference + ")");
                            send(resultToAdopter);

                            updateUIStats();
                            updateAnimalTable();
                        }
                    } else if ("list-animals".equalsIgnoreCase(content)) {

                        StringBuilder response = new StringBuilder();

                        for (String animalAgentName : allAnimals) {
                            ACLMessage request = new ACLMessage(ACLMessage.REQUEST);
                            request.addReceiver(new AID(animalAgentName, AID.ISLOCALNAME));
                            request.setContent("full-status");
                            send(request);

                            MessageTemplate mt = MessageTemplate.MatchSender(new AID(animalAgentName, AID.ISLOCALNAME));
                            ACLMessage reply = blockingReceive(mt, 1000);

                            if (reply != null) {
                                response.append(reply.getContent()).append(";");
                            }
                        }

                        ACLMessage reply = msg.createReply();
                        reply.setConversationId(msg.getConversationId());
                        reply.setContent(response.toString());
                        send(reply);
                    } else if (content.startsWith("new-animal:")) {
                        String animalName = content.split(":")[1];

                        if (!allAnimals.contains(animalName)) {
                            allAnimals.add(animalName);
                            logEvent("Manager registered new animal: " + animalName);
                            updateUIStats();
                            updateAnimalTable();
                        }
                    }

                } else {
                    block();
                }
            }
        });

        addBehaviour(new TickerBehaviour(this, 7000) {
            @Override
            protected void onTick() {
                printStatistics();
                updateUIStats();
                updateAnimalTable();
            }
        });

        addBehaviour(new TickerBehaviour(this, 9000) {
            @Override
            protected void onTick() {
                assignCareTasks();
            }
        });
    }

    private void printStatistics() {
        int availableAnimals = allAnimals.size() - adoptedAnimals.size();

        System.out.println("\n===== SHELTER STATISTICS =====");
        System.out.println("Total animals: " + allAnimals.size());
        System.out.println("Available animals: " + availableAnimals);
        System.out.println("Adopted animals: " + adoptedAnimals.size());
        System.out.println("Adopted list: " + adoptedAnimals);
        System.out.println("Adoption requests: " + adoptionRequests);
        System.out.println("Successful adoptions: " + successfulAdoptions);
        System.out.println("Rejected adoptions: " + rejectedAdoptions);
        System.out.println("Feed actions: " + feedActions);
        System.out.println("Play actions: " + playActions);
        System.out.println("Treatment actions: " + treatmentActions);
        System.out.println("Random events: " + randomEvents);
        System.out.println("==============================\n");

        logEvent("Stats updated: total=" + allAnimals.size()
                + ", available=" + (allAnimals.size() - adoptedAnimals.size())
                + ", adopted=" + adoptedAnimals.size()
                + ", requests=" + adoptionRequests
                + ", success=" + successfulAdoptions
                + ", rejected=" + rejectedAdoptions
                + ", feed=" + feedActions
                + ", play=" + playActions
                + ", treat=" + treatmentActions
                + ", random=" + randomEvents);
    }

    private void updateUIStats() {
        if (ui != null) {
            int total = allAnimals.size();
            int adopted = adoptedAnimals.size();
            int available = total - adopted;

            SwingUtilities.invokeLater(() -> {
                ui.updateScenario(currentScenario);
                ui.updateStats(total, available, adopted, adoptionRequests, successfulAdoptions, rejectedAdoptions,
                        feedActions, playActions, treatmentActions, randomEvents);
            });
        }
    }

    private void updateAnimalTable() {
        if (ui == null) {
            return;
        }

        List<AnimalStatus> animalStatuses = new ArrayList<>();
        List<String> criticalAnimals = new ArrayList<>();
        List<String> warningAnimals = new ArrayList<>();

        for (String animalAgentName : allAnimals) {
            ACLMessage request = new ACLMessage(ACLMessage.REQUEST);
            request.addReceiver(new AID(animalAgentName, AID.ISLOCALNAME));
            request.setContent("full-status");
            send(request);

            MessageTemplate mt = MessageTemplate.MatchSender(new AID(animalAgentName, AID.ISLOCALNAME));
            ACLMessage reply = blockingReceive(mt, 1000);

            if (reply != null) {
                String[] parts = reply.getContent().split(",");

                if (parts.length == 7) {
                    int health = Integer.parseInt(parts[3]);
                    int hunger = Integer.parseInt(parts[4]);
                    int happiness = Integer.parseInt(parts[5]);
                    boolean adopted = Boolean.parseBoolean(parts[6]);

                    String priority = calculatePriority(health, hunger, happiness, adopted);

                    AnimalStatus status = new AnimalStatus(
                            parts[0],
                            parts[1],
                            parts[2],
                            health,
                            hunger,
                            happiness,
                            adopted,
                            priority
                    );
                    animalStatuses.add(status);

                    if (!status.isAdopted()) {
                        if ("CRITICAL".equals(status.getPriority())) {
                            criticalAnimals.add(status.getName());
                        } else if ("WARNING".equals(status.getPriority())) {
                            warningAnimals.add(status.getName());
                        }
                    }
                }
            }
        }

        animalStatuses.sort((a1, a2) -> {
            if (a1.isAdopted() != a2.isAdopted()) {
                return Boolean.compare(a1.isAdopted(), a2.isAdopted());
            }

            // 1. Priority: CRITICAL > WARNING > NORMAL
            int p1 = getPriorityValue(a1.getPriority());
            int p2 = getPriorityValue(a2.getPriority());

            if (p1 != p2) {
                return Integer.compare(p2, p1);
            }

            // 2. Health: lower health first
            if (a1.getHealth() != a2.getHealth()) {
                return Integer.compare(a1.getHealth(), a2.getHealth());
            }

            // 3. Hunger: higher hunger first
            if (a1.getHunger() != a2.getHunger()) {
                return Integer.compare(a2.getHunger(), a1.getHunger());
            }

            // 4. Happiness: lower happiness first
            return Integer.compare(a1.getHappiness(), a2.getHappiness());
        });

        List<String> alertParts = new ArrayList<>();

        if (!criticalAnimals.isEmpty()) {
            alertParts.add(buildAlertSummary("CRITICAL", criticalAnimals, "need urgent attention"));
        }

        if (!warningAnimals.isEmpty()) {
            alertParts.add(buildAlertSummary("WARNING", warningAnimals, "need attention"));
        }

        String alertText;
        if (alertParts.isEmpty()) {
            alertText = "All animals are doing well 🐾";
        } else {
            alertText = String.join(" | ", alertParts);
        }

        SwingUtilities.invokeLater(() -> {
            ui.updateAnimalTable(animalStatuses);
            ui.updateAlerts(alertText);
        });
    }

    private void logEvent(String event) {
        System.out.println(event);

        if (ui != null) {
            SwingUtilities.invokeLater(() -> ui.appendEvent(event));
        }
    }

    private void assignCareTasks() {
        for (String animalAgentName : allAnimals) {
            ACLMessage request = new ACLMessage(ACLMessage.REQUEST);
            request.addReceiver(new AID(animalAgentName, AID.ISLOCALNAME));
            request.setContent("care-status");
            send(request);

            MessageTemplate mt = MessageTemplate.MatchSender(new AID(animalAgentName, AID.ISLOCALNAME));
            ACLMessage reply = blockingReceive(mt, 1000);

            if (reply != null) {
                String[] parts = reply.getContent().split(",");

                int health = Integer.parseInt(parts[0]);
                int hunger = Integer.parseInt(parts[1]);
                int happiness = Integer.parseInt(parts[2]);
                boolean adopted = Boolean.parseBoolean(parts[3]);

                if (!adopted) {
                    if (health <= 50) {
                        sendVetTask(animalAgentName, "treat");
                    }

                    if (hunger >= 70) {
                        sendVolunteerTask(animalAgentName, "feed");
                    } else if (happiness <= 40) {
                        sendVolunteerTask(animalAgentName, "play");
                    }
                }
            }
        }
    }

    private void sendVolunteerTask(String animalName, String task) {
        String volunteerName = volunteers[volunteerIndex];
        volunteerIndex = (volunteerIndex + 1) % volunteers.length;

        ACLMessage taskMsg = new ACLMessage(ACLMessage.INFORM);
        taskMsg.addReceiver(new AID(volunteerName, AID.ISLOCALNAME));
        taskMsg.setContent("help:" + animalName + ":" + task);
        send(taskMsg);

        logEvent("Manager assigned " + task + " task for " + animalName + " to " + volunteerName);
    }

    private void sendVetTask(String animalName, String task) {
        String vetName = veterinarians[vetIndex];
        vetIndex = (vetIndex + 1) % veterinarians.length;

        ACLMessage taskMsg = new ACLMessage(ACLMessage.INFORM);
        taskMsg.addReceiver(new AID(vetName, AID.ISLOCALNAME));
        taskMsg.setContent("help:" + animalName + ":" + task);
        send(taskMsg);

        logEvent("Manager assigned " + task + " task for " + animalName + " to " + vetName);
    }

    private String calculatePriority(int health, int hunger, int happiness, boolean adopted) {
        if (adopted) {
            return "ADOPTED";
        }

        if (health <= 40 || hunger >= 85 || happiness <= 15) {
            return "CRITICAL";
        }

        if (health <= 60 || hunger >= 70 || happiness <= 35) {
            return "WARNING";
        }

        return "NORMAL";
    }

    private int getPriorityValue(String priority) {
        return switch (priority) {
            case "CRITICAL" -> 3;
            case "WARNING" -> 2;
            case "NORMAL" -> 1;
            default -> 0;
        };
    }

    private String buildAlertSummary(String level, List<String> animalNames, String message) {
        int maxNamesToShow = 3;
        int count = animalNames.size();
        String animalWord = count == 1 ? "animal" : "animals";

        if (count <= maxNamesToShow) {
            return level + ": " + count + " " + animalWord + " " + message + ": " +
                    String.join(", ", animalNames);
        }

        List<String> shownNames = animalNames.subList(0, maxNamesToShow);
        int remaining = count - maxNamesToShow;

        return level + ": " + count + " " + animalWord + " " + message + ": " +
                String.join(", ", shownNames) + " +" + remaining + " more";
    }
}