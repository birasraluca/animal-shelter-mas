package animalshelter.model;

public class AnimalStatus {
    private String agentName;
    private String name;
    private String species;
    private int health;
    private int hunger;
    private int happiness;
    private boolean adopted;
    private String priority;

    public AnimalStatus(String agentName, String name, String species, int health, int hunger, int happiness, boolean adopted, String priority) {
        this.agentName = agentName;
        this.name = name;
        this.species = species;
        this.health = health;
        this.hunger = hunger;
        this.happiness = happiness;
        this.adopted = adopted;
        this.priority = priority;
    }

    public String getAgentName() {
        return agentName;
    }

    public String getName() {
        return name;
    }

    public String getSpecies() {
        return species;
    }

    public int getHealth() {
        return health;
    }

    public int getHunger() {
        return hunger;
    }

    public int getHappiness() {
        return happiness;
    }

    public String getPriority() {
        return priority;
    }

    public boolean isAdopted() {
        return adopted;
    }
}