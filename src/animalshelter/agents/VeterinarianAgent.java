package animalshelter.agents;

import jade.core.AID;
import jade.core.Agent;
import jade.lang.acl.ACLMessage;
import jade.core.behaviours.CyclicBehaviour;

public class VeterinarianAgent extends Agent {

    @Override
    protected void setup() {
        System.out.println(getLocalName() + ": Veterinarian is ready.");

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();

                if (msg != null) {
                    String content = msg.getContent();

                    if (content.startsWith("help:")) {
                        String[] parts = content.split(":");

                        if (parts.length == 3) {
                            String animalName = parts[1];
                            String actionType = parts[2];

                            if ("treat".equalsIgnoreCase(actionType)) {
                                ACLMessage treatMsg = new ACLMessage(ACLMessage.INFORM);
                                treatMsg.addReceiver(new AID(animalName, AID.ISLOCALNAME));
                                treatMsg.setContent("treat");
                                send(treatMsg);

                                ACLMessage logMsg = new ACLMessage(ACLMessage.INFORM);
                                logMsg.addReceiver(new AID("manager", AID.ISLOCALNAME));
                                logMsg.setContent("log:Veterinarian " + getLocalName()
                                        + " executed manager task: treat for " + animalName);
                                send(logMsg);

                                System.out.println(getLocalName() + " received manager task: treat for " + animalName);
                            }
                        }
                    }
                } else {
                    block();
                }
            }
        });
    }
}