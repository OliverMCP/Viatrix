# JavaProjektaTeam-WS25
A Java application that interfaces with the SUMO simulator to model road networks, test traffic control algorithms, and visualize results
# 🚦 Real-Time Traffic Simulation with SUMO

## Project Description
This Java-based platform simulates real-time urban traffic using the SUMO mobility engine via the TraaS API.  
It provides an interactive GUI to visualize vehicles, traffic lights, and road networks, allowing user interaction and adaptive traffic control.

### Core Features
- Live SUMO integration (step simulation in real time)
- Interactive map visualization (vehicles, traffic lights, zoom/pan)
- Vehicle injection & control
- Traffic light management
- Real-time statistics & analytics
- Exportable CSV/PDF reports

### Additional Features (Recommended)
- Stress testing tools for heavy traffic
- Adaptive traffic control experimentation
- Optional 3D rendering using JavaFX

... [from Adama Ndiaye] ...
---

## 🎯 Analytics Module Development Plan

### 📊 Overview
Develop the `core.analytics` module to collect, visualize, and export SUMO simulation statistics.

### 🛠️ Technology Stack
- **CSV Export**: Apache Commons CSV
- **PDF Export**: iTextPDF  
- **Visualization**: JavaFX Charts
- **Data Source**: SUMO TraaS API

### 📋 Implementation Phases

#### Phase 1: Export Foundation
- [ ] Create `analytics/export/` package
- [ ] Implement `CSVExporter.java`
- [ ] Add required dependencies

#### Phase 2: PDF Reports
- [ ] Implement `PDFExporter.java`
- [ ] Generate professional reports

#### Phase 3: Integration
- [ ] Connect with SUMO TraaS API
- [ ] Integrate with existing AnalyticsService

### 🚀 Immediate Next Steps
1. Add dependencies to `pom.xml`
2. Create CSV exporter with sample data
3. Test export functionality

---
