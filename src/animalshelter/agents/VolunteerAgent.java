package animalshelter.agents;

import jade.core.AID;
import jade.core.Agent;
import jade.lang.acl.ACLMessage;
import jade.core.behaviours.CyclicBehaviour;

public class VolunteerAgent extends Agent {

    @Override
    protected void setup() {
        System.out.println(getLocalName() + ": Volunteer is ready.");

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

                            ACLMessage actionMsg = new ACLMessage(ACLMessage.INFORM);
                            actionMsg.addReceiver(new AID(animalName, AID.ISLOCALNAME));
                            actionMsg.setContent(actionType);
                            send(actionMsg);

                            ACLMessage logMsg = new ACLMessage(ACLMessage.INFORM);
                            logMsg.addReceiver(new AID("manager", AID.ISLOCALNAME));
                            logMsg.setContent("log:Volunteer " + getLocalName()
                                    + " executed manager task: " + actionType + " for " + animalName);
                            send(logMsg);

                            System.out.println(getLocalName() + " received manager task: "
                                    + actionType + " for " + animalName);
                        }
                    }
                } else {
                    block();
                }
            }
        });
    }
}