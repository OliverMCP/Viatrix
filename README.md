# Viatrix
A Java application to display and control the SUMO simulator, test traffic and visualize results in real time.

## Build Process
### Prerequisites
- Java 22 or higher
- SUMO is installed and configured in your system PATH

Double-click on *run.cmd* (or *run.sh* if you're running on Linux/Mac) \
**Note:** You will have to type ``chmod  +x run.sh`` into the terminal first to make *run.sh* executable

## Features MS1 & MS2:
- Real-time interaction with SUMO traffic simulator
- JavaFX-based graphical user interface (GUI)
- Visualization of vehicles and lanes on a static map
- Real-time data retrieval and display of vehicle statistics
- Injection of test traffic into the simulation
- Zoom and pan functionality for map navigation

## Milestones
### Milestone I:
- Basic JavaFX-UI skeleton
- Domain layer classes (DTOs)
- OO-Wrapper and SUMO integration (step simulation in real time)
- Simulation classes (SimulationManager, SimulationState)
- SimulationManager: polling thread 

### Milestone II:
- Real-time data retrieval from SUMO (vehicles, traffic lights)
- Optimized Simulation Thread Loop
- Basic map visualization (static background, no zoom/pan)
- View classes for vehicles and lanes
- Added core classes: VehicleStats, AnalyticsResult, StatisticsCalculator
- Added CSV & PDF export functionality for simulation statistics
- Added important GUI Views

### Next Milestone:
- Visualize traffic lights
- Add remaining GUI views
- Add real-time statistics & analytics visualization
- Add exportable CSV/PDF reports for statistics
- Implement GUI Functionality

## Team
- **Oliver Martin Cavalcanti Priewe**
- **Farah Bougine**
- **Sarah Kuhweide**
- **Adama Ndiaye**
- **Awa Ndiaye**
