# Viatrix
A Java application to display and control the SUMO simulator, test traffic and visualize results in real time.

## Build Process
### Prerequisites
- Java 22 or higher
- SUMO is installed and configured in your system PATH

Double-click on *run.cmd* (or *run.sh* if you're running on Linux/Mac) \
**Note:** You will have to type ``chmod  +x run.sh`` into the terminal first to make *run.sh* executable

A detailed user guide can be found in the [User Documentation](docs/user_doc.pdf).

## Features MS1, MS2 & MS3:
- Real-time interaction with SUMO traffic simulator
- JavaFX-based graphical user interface (GUI) with modern AtlantaFX themes
- Visualization of vehicles, lanes, and junctions on a dynamic map
- **Dynamic Filter System**: Logical grouping (AND/OR) to filter vehicles by type, class, speed, or color
- **Real-time Analytics**: Live line charts for CO2 emissions, fuel consumption, and average speed
- **Data Export**: Comprehensive PDF reports and CSV exports for simulation results
- **Traffic Light Control**: Inspection of signal programs and phase timings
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

### Milestone III (Current):
- **Advanced Filtering**: Implementation of a dynamic FilterView and FilterPredicateFactory for complex vehicle queries
- **Analytics Dashboard**: Integration of real-time charts and metric tracking (CO2, Speed, Fuel)
- **Junction & TLS Visualization**: Added JunctionView and logic to inspect Traffic Light Signal (TLS) phases
- **Refined GUI**: Integrated Sidebar-Accordion, theme switching, and modular controller architecture
- **Enhanced Export**: Multi-format export system (PDF with chart snapshots and CSV datasets)
- **Code Quality**: Full documentation with JavaDocs and optimized event-driven UI updates

## Architectural Decisions (MS3)
To ensure scalability and maintainability, the following design patterns and architectural choices were made during Milestone III:

* **Composite Pattern for UI (Filter System)**: The dynamic filtering UI is built using a composite structure (`FilterView` -> `FilterGroupView` -> `FilterRowView`). This allows the user to create infinitely nested logical combinations of filters without hardcoding specific UI states.
* **Strategy Pattern for Filtering**: The `FilterPredicateFactory` uses a strategy-like approach to convert UI-based `FilterRequests` into functional Java Predicates. This decouples the graphical user interface from the simulation's logic.
* **Singleton Pattern**: The `SimulationManager` is implemented as a Singleton to ensure that only one simulation context exists across all controllers (Main, Playback, Analytics), preventing data inconsistency.
* **Observer Pattern (JavaFX Properties)**: Real-time updates for charts and the time-label use JavaFX Property-Binding and Listeners. This ensures the UI remains responsive and automatically reflects changes in the `SimulationState` without manual refreshing.
* **DTO (Data Transfer Object) Pattern**: For communication between the TraaS wrapper and the GUI, DTOs are used to transfer snapshots of vehicle and traffic light data. This prevents threading issues and reduces the overhead of the remote-control interface.

More Information about the architectural decisions can be found in the [Architecture Documentation](docs/technical_doc.pdf).


## Future Outlook:
- Implement 3D map visualization
- Adaptive traffic light optimization algorithms

## Team
- **Oliver Martin Cavalcanti Priewe**
- **Farah Bougine**
- **Sarah Kuhweide**
- **Adama Ndiaye**
- **Awa Ndiaye**