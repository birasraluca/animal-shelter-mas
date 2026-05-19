package animalshelter;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentController;
import jade.wrapper.ContainerController;
import java.util.Random;
import animalshelter.agents.AdopterAgent;
import animalshelter.agents.AnimalAgent;
import animalshelter.agents.ShelterManagerAgent;
import animalshelter.agents.VeterinarianAgent;
import animalshelter.agents.VolunteerAgent;

public class Main {
    public static void main(String[] args) {
        System.out.println("Starting JADE...");

        Runtime runtime = Runtime.instance();
        Profile profile = new ProfileImpl();

        String scenarioMode = "NORMAL";

        profile.setParameter(Profile.GUI, "true");
        profile.setParameter(Profile.LOCAL_PORT, "1100");

        try {
            ContainerController mainContainer = runtime.createMainContainer(profile);

            Object[] managerData = {scenarioMode, "animal1", "animal2", "animal3", "animal4", "animal5"};

            AgentController manager = mainContainer.createNewAgent(
                    "manager",
                    ShelterManagerAgent.class.getName(),
                    managerData
            );

            Object[] animal1Data = {"Bella", "Dog", 80, 60, 75, false, scenarioMode};
            Object[] animal2Data = {"Milo", "Cat", 60, 40, 45, false, scenarioMode};
            Object[] animal3Data = {"Luna", "Rabbit", 70, 55, 35, false, scenarioMode};
            Object[] animal4Data = {"Daisy", "Cat", 65, 45, 50, false, scenarioMode};
            Object[] animal5Data = {"Rocky", "Dog", 75, 55, 70, false, scenarioMode};

            AgentController animal1 = mainContainer.createNewAgent(
                    "animal1",
                    AnimalAgent.class.getName(),
                    animal1Data
            );

            AgentController animal2 = mainContainer.createNewAgent(
                    "animal2",
                    AnimalAgent.class.getName(),
                    animal2Data
            );

            AgentController animal3 = mainContainer.createNewAgent(
                    "animal3",
                    AnimalAgent.class.getName(),
                    animal3Data
            );

            AgentController animal4 = mainContainer.createNewAgent(
                    "animal4",
                    AnimalAgent.class.getName(),
                    animal4Data
            );

            AgentController animal5 = mainContainer.createNewAgent(
                    "animal5",
                    AnimalAgent.class.getName(),
                    animal5Data
            );

            Object[] volunteer1Data = {"animal1", "animal2"};
            Object[] volunteer2Data = {"animal3", "animal4"};
            Object[] volunteer3Data = {"animal5", "animal1"};
            Object[] volunteer4Data = {"animal2", "animal3"};
            Object[] volunteer5Data = {"animal4", "animal5"};

            AgentController volunteer1 = mainContainer.createNewAgent(
                    "volunteer1",
                    VolunteerAgent.class.getName(),
                    volunteer1Data
            );

            AgentController volunteer2 = mainContainer.createNewAgent(
                    "volunteer2",
                    VolunteerAgent.class.getName(),
                    volunteer2Data
            );

            AgentController volunteer3 = mainContainer.createNewAgent(
                    "volunteer3",
                    VolunteerAgent.class.getName(),
                    volunteer3Data
            );

            AgentController volunteer4 = mainContainer.createNewAgent(
                    "volunteer4",
                    VolunteerAgent.class.getName(),
                    volunteer4Data
            );

            AgentController volunteer5 = mainContainer.createNewAgent(
                    "volunteer5",
                    VolunteerAgent.class.getName(),
                    volunteer5Data
            );

            Object[] adopter1Data = {4000, "DOG"};
            Object[] adopter2Data = {10000, "CAT"};
            Object[] adopter3Data = {16000, "RABBIT"};
            Object[] adopter4Data = {22000, "HEALTH"};
            Object[] adopter5Data = {28000, "HAPPINESS"};
            Object[] adopter6Data = {34000, "LOW_HUNGER"};

            AgentController adopter1 = mainContainer.createNewAgent(
                    "adopter1",
                    AdopterAgent.class.getName(),
                    adopter1Data
            );

            AgentController adopter2 = mainContainer.createNewAgent(
                    "adopter2",
                    AdopterAgent.class.getName(),
                    adopter2Data
            );

            AgentController adopter3 = mainContainer.createNewAgent(
                    "adopter3",
                    AdopterAgent.class.getName(),
                    adopter3Data
            );

            AgentController adopter4 = mainContainer.createNewAgent(
                    "adopter4",
                    AdopterAgent.class.getName(),
                    adopter4Data
            );

            AgentController adopter5 = mainContainer.createNewAgent(
                    "adopter5",
                    AdopterAgent.class.getName(),
                    adopter5Data
            );

            AgentController adopter6 = mainContainer.createNewAgent(
                    "adopter6",
                    AdopterAgent.class.getName(),
                    adopter6Data
            );

            Object[] vet1Data = {"animal1", "animal2", "animal3"};
            Object[] vet2Data = {"animal4", "animal5"};

            AgentController vet1 = mainContainer.createNewAgent(
                    "vet1",
                    VeterinarianAgent.class.getName(),
                    vet1Data
            );

            AgentController vet2 = mainContainer.createNewAgent(
                    "vet2",
                    VeterinarianAgent.class.getName(),
                    vet2Data
            );

            manager.start();
            animal1.start();
            animal2.start();
            animal3.start();
            animal4.start();
            animal5.start();
            volunteer1.start();
            volunteer2.start();
            volunteer3.start();
            volunteer4.start();
            volunteer5.start();
            adopter1.start();
            adopter2.start();
            adopter3.start();
            adopter4.start();
            adopter5.start();
            adopter6.start();
            vet1.start();
            vet2.start();

            System.out.println("All agents started successfully.");

            scheduleAnimalArrival(mainContainer, "animal6", 18000, scenarioMode);
            scheduleAnimalArrival(mainContainer, "animal7", 28000, scenarioMode);
            scheduleAnimalArrival(mainContainer, "animal8", 38000, scenarioMode);

        } catch (Exception e) {
            System.out.println("Error while starting the platform or agents:");
            e.printStackTrace();
        }
    }

    private static Object[] generateRandomAnimalData(String scenarioMode) {
        Random random = new Random();

        String[] names = {"Charlie", "Coco", "Snow", "Buddy", "Misty", "Ruby", "Max", "Loki"};
        String[] speciesList = {"Dog", "Cat", "Rabbit"};

        String name = names[random.nextInt(names.length)];
        String species = speciesList[random.nextInt(speciesList.length)];

        int health = 60 + random.nextInt(21);
        int hunger = 35 + random.nextInt(26);
        int happiness = 45 + random.nextInt(31);

        return new Object[]{name, species, health, hunger, happiness, false, scenarioMode};
    }

    private static void scheduleAnimalArrival(ContainerController mainContainer,
                                              String agentId,
                                              long delay,
                                              String scenarioMode) {
        new Thread(() -> {
            try {
                Thread.sleep(delay);

                Object[] animalData = generateRandomAnimalData(scenarioMode);
                System.out.println(agentId + " data: " + java.util.Arrays.toString(animalData));

                AgentController animal = mainContainer.createNewAgent(
                        agentId,
                        AnimalAgent.class.getName(),
                        animalData
                );

                animal.start();

                System.out.println("Dynamic animal " + agentId + " started successfully.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}