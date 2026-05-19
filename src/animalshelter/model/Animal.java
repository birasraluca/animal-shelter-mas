package animalshelter.model;

public class Animal {
    private String name;
    private String species;
    private int health;
    private int hunger;
    private int happiness;
    private boolean adopted;

    public Animal(String name, String species, int health, int hunger, int happiness, boolean adopted) {
        this.name = name;
        this.species = species;
        this.health = health;
        this.hunger = hunger;
        this.happiness = happiness;
        this.adopted = adopted;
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

    public boolean isAdopted() {
        return adopted;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public void setHunger(int hunger) {
        this.hunger = hunger;
    }

    public void setHappiness(int happiness) {
        this.happiness = happiness;
    }

    public void setAdopted(boolean adopted) {
        this.adopted = adopted;
    }

    public void increaseHunger(int amount) {
        hunger += amount;
        if (hunger > 100) {
            hunger = 100;
        }
    }

    public void decreaseHunger(int amount) {
        hunger -= amount;
        if (hunger < 0) {
            hunger = 0;
        }
    }

    public void increaseHealth(int amount) {
        health += amount;
        if (health > 100) {
            health = 100;
        }
    }

    public void decreaseHealth(int amount) {
        health -= amount;
        if (health < 0) {
            health = 0;
        }
    }

    public void increaseHappiness(int amount) {
        happiness += amount;
        if (happiness > 100) {
            happiness = 100;
        }
    }

    public void decreaseHappiness(int amount) {
        happiness -= amount;
        if (happiness < 0) {
            happiness = 0;
        }
    }

    @Override
    public String toString() {
        return "Animal{name='" + name + "', species='" + species +
                "', health=" + health + ", hunger=" + hunger +
                ", happiness=" + happiness + ", adopted=" + adopted + "}";
    }
}