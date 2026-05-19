package animalshelter.agents;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.WakerBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

public class AdopterAgent extends Agent {

    private long delay;
    private String preference;

    @Override
    protected void setup() {
        System.out.println(getLocalName() + ": Adopter is ready.");

        Object[] args = getArguments();

        if (args != null && args.length >= 1) {
            delay = ((Number) args[0]).longValue();

            if (args.length >= 2) {
                preference = (String) args[1];
            } else {
                preference = "BALANCED";
            }
        } else {
            delay = 2000;
            preference = "BALANCED";
        }

        System.out.println(getLocalName() + " preference: " + preference);

        addBehaviour(new WakerBehaviour(this, delay) {
            @Override
            protected void onWake() {
                ACLMessage requestList = new ACLMessage(ACLMessage.REQUEST);
                requestList.addReceiver(new AID("manager", AID.ISLOCALNAME));
                requestList.setContent("list-animals");
                requestList.setConversationId("list-animals-request");
                send(requestList);

                MessageTemplate mt = MessageTemplate.and(
                        MessageTemplate.MatchSender(new AID("manager", AID.ISLOCALNAME)),
                        MessageTemplate.MatchConversationId("list-animals-request")
                );

                ACLMessage listReply = blockingReceive(mt, 2000);

                if (listReply != null) {
                    String data = listReply.getContent();

                    String[] animals = data.split(";");

                    String bestAnimal = null;
                    int bestScore = -9999;

                    for (String entry : animals) {
                        if (entry.isEmpty()) continue;

                        String[] parts = entry.split(",");

                        String agentName = parts[0];
                        String displayName = parts[1];
                        String species = parts[2];
                        int health = Integer.parseInt(parts[3]);
                        int hunger = Integer.parseInt(parts[4]);
                        int happiness = Integer.parseInt(parts[5]);
                        boolean adopted = Boolean.parseBoolean(parts[6]);

                        int score = calculateScore(species, health, hunger, happiness, adopted);

                        System.out.println(getLocalName() + " evaluated " + displayName
                                + " (" + species + ") with score " + score);

                        if (score > bestScore) {
                            bestScore = score;
                            bestAnimal = agentName;
                        }
                    }

                    if (bestAnimal != null) {
                        ACLMessage adoptRequest = new ACLMessage(ACLMessage.REQUEST);
                        adoptRequest.addReceiver(new AID("manager", AID.ISLOCALNAME));
                        adoptRequest.setContent("adopt:" + bestAnimal + ":" + preference);
                        send(adoptRequest);

                        System.out.println(getLocalName() + " chose to adopt " + bestAnimal
                                + " using preference " + preference);
                    }
                }
            }
        });

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();

                if (msg != null) {
                    System.out.println(getLocalName() + " received response from "
                            + msg.getSender().getLocalName() + ": " + msg.getContent());
                } else {
                    block();
                }
            }
        });
    }

    private int calculateScore(String species, int health, int hunger, int happiness, boolean adopted) {
        if (adopted) {
            return -9999;
        }

        int score;

        switch (preference.toUpperCase()) {
            case "DOG":
                score = health + happiness - hunger;
                if ("Dog".equalsIgnoreCase(species)) {
                    score += 100;
                }
                break;

            case "CAT":
                score = health + happiness - hunger;
                if ("Cat".equalsIgnoreCase(species)) {
                    score += 100;
                }
                break;

            case "RABBIT":
                score = health + happiness - hunger;
                if ("Rabbit".equalsIgnoreCase(species)) {
                    score += 100;
                }
                break;

            case "HEALTH":
                score = (health * 3) + happiness - hunger;
                break;

            case "HAPPINESS":
                score = (happiness * 3) + health - hunger;
                break;

            case "LOW_HUNGER":
                score = health + happiness + (100 - hunger) * 2;
                break;

            case "BALANCED":
            default:
                score = health + happiness - hunger;
                break;
        }

        return score;
    }
}