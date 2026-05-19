package animalshelter.agents;

import animalshelter.model.Animal;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;
import java.util.Random;

public class AnimalAgent extends Agent {

    private Animal animal;
    private final Random random = new Random();
    private String scenarioMode = "NORMAL";

    @Override
    protected void setup() {
        Object[] args = getArguments();

        if (args != null && args.length >= 6) {
            String name = (String) args[0];
            String species = (String) args[1];
            int health = (int) args[2];
            int hunger = (int) args[3];
            int happiness = (int) args[4];
            boolean adopted = (boolean) args[5];

            if (args.length >= 7) {
                scenarioMode = (String) args[6];
            }

            animal = new Animal(name, species, health, hunger, happiness, adopted);

            System.out.println(getLocalName() + " running in scenario mode: " + scenarioMode);

            System.out.println(getLocalName() + " is ready: " + animal);

            ACLMessage registerMsg = new ACLMessage(ACLMessage.INFORM);
            registerMsg.addReceiver(new jade.core.AID("manager", jade.core.AID.ISLOCALNAME));
            registerMsg.setContent("new-animal:" + getLocalName());
            send(registerMsg);

            addBehaviour(new TickerBehaviour(this, 6000) {
                @Override
                protected void onTick() {
                    if (!animal.isAdopted()) {
                        int hungerIncrease = 6;
                        int happinessDecrease = 4;
                        int randomEventThreshold = 10;

                        if ("BUSY".equalsIgnoreCase(scenarioMode)) {
                            hungerIncrease = 8;
                            happinessDecrease = 6;
                            randomEventThreshold = 15;
                        } else if ("EMERGENCY".equalsIgnoreCase(scenarioMode)) {
                            hungerIncrease = 11;
                            happinessDecrease = 8;
                            randomEventThreshold = 25;
                        }

                        ACLMessage logMsg = new ACLMessage(ACLMessage.INFORM);
                        animal.increaseHunger(hungerIncrease);
                        animal.decreaseHappiness(happinessDecrease);

                        if (animal.getHunger() >= 80) {
                            animal.decreaseHealth(5);
                        }

                        int eventChance = random.nextInt(100);

                        if (eventChance < randomEventThreshold) {
                            int eventType = random.nextInt(3);

                            switch (eventType) {
                                case 0:
                                    animal.decreaseHealth(10);
                                    System.out.println(getLocalName() + " had a sudden health drop!");


                                    logMsg.addReceiver(new jade.core.AID("manager", jade.core.AID.ISLOCALNAME));
                                    logMsg.setContent("log:Random event - " + getLocalName() + " had a sudden health drop");
                                    send(logMsg);
                                    break;
                                case 1:
                                    animal.increaseHunger(15);
                                    System.out.println(getLocalName() + " became suddenly hungrier!");

                                    logMsg.addReceiver(new jade.core.AID("manager", jade.core.AID.ISLOCALNAME));
                                    logMsg.setContent("log:Random event - " + getLocalName() + " became suddenly hungrier!");
                                    send(logMsg);
                                    break;
                                case 2:
                                    animal.decreaseHappiness(12);
                                    System.out.println(getLocalName() + " became suddenly sad!");

                                    logMsg.addReceiver(new jade.core.AID("manager", jade.core.AID.ISLOCALNAME));
                                    logMsg.setContent("log:Random event - " + getLocalName() + " became suddenly sad!");
                                    send(logMsg);
                                    break;
                            }
                        }

                        System.out.println(getLocalName() + " updated state: " + animal);
                    }
                }
            });

            addBehaviour(new CyclicBehaviour() {
                @Override
                public void action() {
                    ACLMessage msg = receive();

                    if (msg != null) {
                        String content = msg.getContent();

                        if ("feed".equalsIgnoreCase(content)) {
                            animal.decreaseHunger(20);
                            System.out.println(getLocalName() + " was fed by "
                                    + msg.getSender().getLocalName() + ". New state: " + animal);

                        } else if ("play".equalsIgnoreCase(content)) {
                            animal.increaseHappiness(25);
                            System.out.println(getLocalName() + " played with "
                                    + msg.getSender().getLocalName() + ". New state: " + animal);

                        } else if ("treat".equalsIgnoreCase(content)) {
                            animal.increaseHealth(20);
                            System.out.println(getLocalName() + " was treated by "
                                    + msg.getSender().getLocalName() + ". New state: " + animal);

                        } else if ("status".equalsIgnoreCase(content)) {
                            ACLMessage reply = msg.createReply();
                            reply.setContent(animal.isAdopted() ? "adopted" : "available");
                            send(reply);

                            System.out.println(getLocalName() + " sent status '"
                                    + reply.getContent() + "' to " + msg.getSender().getLocalName());

                        } else if ("care-status".equalsIgnoreCase(content)) {
                            ACLMessage reply = msg.createReply();
                            reply.setContent(
                                    animal.getHealth() + "," +
                                            animal.getHunger() + "," +
                                            animal.getHappiness() + "," +
                                            animal.isAdopted()
                            );
                            send(reply);

                            System.out.println(getLocalName() + " sent care-status to "
                                    + msg.getSender().getLocalName() + ": " + reply.getContent());

                        } else if ("full-status".equalsIgnoreCase(content)) {
                            ACLMessage reply = msg.createReply();
                            reply.setContent(
                                    getLocalName() + "," +
                                            animal.getName() + "," +
                                            animal.getSpecies() + "," +
                                            animal.getHealth() + "," +
                                            animal.getHunger() + "," +
                                            animal.getHappiness() + "," +
                                            animal.isAdopted()
                            );
                            send(reply);

                            System.out.println(getLocalName() + " sent full-status to "
                                    + msg.getSender().getLocalName() + ": " + reply.getContent());

                        } else if ("adopt".equalsIgnoreCase(content)) {
                            if (!animal.isAdopted()) {
                                animal.setAdopted(true);
                                System.out.println(getLocalName() + " has been adopted!");

                                ACLMessage reply = msg.createReply();
                                reply.setContent("adoption-confirmed");
                                send(reply);
                            } else {
                                ACLMessage reply = msg.createReply();
                                reply.setContent("already-adopted");
                                send(reply);
                            }
                        }
                    } else {
                        block();
                    }
                }
            });

        } else {
            System.out.println(getLocalName() + ": No valid animal data received.");
        }
    }
}