# Viatrix
A Java application to display and control the SUMO simulator, test traffic and visualize results in real time.

## Build Process

There are two ways to build and run this application. You can either

### 1. Build manually

#### Windows:
```sh

./mvnw.cmd clean package
./mvnw.cmd exec:java -Dexec.mainClass="de.fhfrankfurt.viatrix.ViatrixApplication"
```

#### Linux/Mac:
```sh

chmod -x run.sh
./run.sh
```

### 2. Execute a script to build
Double-click on *run.cmd* (Or *run.sh* if you're running on Linux/Mac) \
**Note:** You will have to type ``chmod  +x run.sh`` in the terminal first to make *run.sh* executable
## Milestones
### Milestone I:
- Basic JavaFX-UI skeleton
- Domain Layer Classes (DTOs)
- OO-Wrapper and SUMO integration (step simulation in real time)
### Next Milestone:
- Interactive map visualization (vehicles, traffic lights, zoom/pan)
- Vehicle injection & control
- Traffic light management
- Real-time statistics & analytics
- Exportable CSV/PDF reports
