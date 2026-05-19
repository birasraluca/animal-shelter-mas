# Animal Shelter Multi-Agent System (MAS)

A Java-based Multi-Agent System (MAS) simulation for managing an animal shelter using the JADE framework.

---

## Features

- Multi-agent architecture using JADE
- Animal agents with dynamic health, hunger, and happiness states
- Shelter manager agent coordinating all activities
- Volunteer and veterinarian agents providing care
- Adopter agents with different adoption preferences
- Real-time Java Swing dashboard
- Dynamic animal arrivals during simulation
- Priority-based alert system
- Scenario modes (NORMAL, BUSY, EMERGENCY)
- Statistics tracking and event logging

---

## Technologies Used

- Java
- JADE (Java Agent DEvelopment Framework)
- Java Swing

---

## Agent Types

### ShelterManagerAgent
- Coordinates the shelter
- Assigns care tasks
- Handles adoption requests
- Updates the dashboard

### AnimalAgent
- Represents an individual animal
- Simulates changing status over time
- Responds to care and adoption actions

### VolunteerAgent
- Feeds and plays with animals

### VeterinarianAgent
- Treats animals with low health

### AdopterAgent
- Chooses animals based on preferences:
  - DOG
  - CAT
  - RABBIT
  - HEALTH
  - HAPPINESS
  - LOW_HUNGER
  - BALANCED

---

## Dashboard Features

- Live animal status table
- Progress bars for:
  - Health
  - Hunger
  - Happiness
- Priority highlighting:
  - NORMAL
  - WARNING
  - CRITICAL
  - ADOPTED
- Event log
- Scenario indicator
- Shelter statistics

---

## Project Structure

```text
animalshelter/
│
├── agents/
│   ├── ShelterManagerAgent.java
│   ├── AnimalAgent.java
│   ├── VolunteerAgent.java
│   ├── VeterinarianAgent.java
│   └── AdopterAgent.java
│
├── gui/
│   ├── ShelterUI.java
│   ├── AnimalTableCellRenderer.java
│   └── ProgressBarRenderer.java
│
├── model/
│   ├── Animal.java
│   └── AnimalStatus.java
│
└── Main.java
```

---

## How to Run

### Requirements

- Java JDK 17+
- JADE 4.6.0
- IntelliJ IDEA (recommended)

### Run

1. Add `jade.jar` to the project classpath
2. Compile the project
3. Run:

```bash
java animalshelter.Main
```

---

## Example Behaviors

- Animals gradually become hungry or unhappy
- Random events may reduce health or happiness
- Volunteers automatically feed or play with animals
- Veterinarians treat unhealthy animals
- Adopters evaluate animals and request adoptions
- New animals can dynamically join the shelter

---

## Future Improvements

- Non-blocking JADE communication
- Database persistence
- More advanced adopter decision algorithms
- Additional care actions
- Improved scalability
- Distributed agent containers

---

## Screenshots

### Dashboard
<img width="1475" height="844" alt="Screenshot 2026-05-19 090821" src="https://github.com/user-attachments/assets/8842439f-03d9-4b02-b082-79c12a5a4718" />


### Console Logs
<img width="737" height="367" alt="Screenshot 2026-05-19 090850" src="https://github.com/user-attachments/assets/9ac54138-b5ca-48f4-a031-4dfb7927a8f6" />
<img width="1292" height="420" alt="Screenshot 2026-05-19 090907" src="https://github.com/user-attachments/assets/b3b52f07-ada3-4108-954c-5bf3b3c34348" />

