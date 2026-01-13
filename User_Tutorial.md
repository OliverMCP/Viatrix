# Viatrix User Guide

**Viatrix** ist eine Java-Anwendung zur **Echtzeit-Verkehrssimulation** mit SUMO.  
Benutzer können Fahrzeuge steuern, Ampeln überwachen und Simulationsergebnisse analysieren.

---

## 1. System Requirements

Stellen Sie sicher, dass Ihr System Folgendes hat:

- **Java 22 oder höher** installiert
- **SUMO (Simulation of Urban Mobility)** installiert und im System-PATH verfügbar

> SUMO muss über das Terminal/Command Line aufrufbar sein.

---

## 2. Installation & Launch

### Windows

1. Viatrix Projekt herunterladen und entpacken
2. Doppelklick auf **`run.cmd`** zum Starten der Anwendung

### Linux / macOS

1. Projekt herunterladen und entpacken
2. Terminal öffnen und ins Projektverzeichnis wechseln
3. Skript ausführbar machen:
```bash
chmod +x run.sh
```

## 3. Main Features

Viatrix bietet folgende Funktionen:

- **Echtzeit-Simulation:** Interagieren Sie direkt mit SUMO, fügen Sie Testfahrzeuge hinzu und steuern Sie Ampeln.  
- **Dynamische Karte & GUI:** JavaFX-basierte Karte mit Zoom- und Pan-Funktion. Fahrzeuge, Straßen und Kreuzungen werden dynamisch angezeigt.  
- **Erweiterte Fahrzeugfilter:** Fahrzeuge nach Typ, Klasse, Farbe oder Geschwindigkeit filtern. Verschachtelte AND/OR-Logik für komplexe Abfragen möglich.  
- **Analytics Dashboard:** Live-Charts für CO2-Emissionen, Treibstoffverbrauch und Durchschnittsgeschwindigkeit.  
- **Datenexport:** Ergebnisse als PDF (mit Charts) oder CSV speichern.  
- **Ampelsteuerung:** Phasen und Signale von Ampeln überwachen und optional ändern.

---

## 4. Using Viatrix

### 4.1 Start a Simulation

1. Viatrix starten.  
2. Simulation oder Szenario auswählen.  
3. **Play** klicken, um die Simulation zu starten.  
4. Fahrzeuge erscheinen auf der Karte in Echtzeit.  
5. **Zoom & Pan** verwenden, um die Karte zu navigieren.

### 4.2 Apply Vehicle Filters

1. **Filter Panel** öffnen.  
2. Filter-Gruppen und Filter-Zeilen erstellen:  
   - Farbe (ColorPicker oder ComboBox)  
   - Fahrzeugtyp (VehicleType)  
   - Fahrzeugklasse (VClass)  
   - Geschwindigkeit (Slider)  
3. Filter anwenden → nur passende Fahrzeuge werden angezeigt.  
4. Verschachtelte Gruppen für komplexe AND/OR-Logik verwenden.  
5. **Reset Filter** → zeigt alle Fahrzeuge wieder an.

### 4.3 Analytics Dashboard

1. **Analytics Dashboard** öffnen.  
2. Live-Charts anzeigen:  
   - CO2-Emissionen  
   - Treibstoffverbrauch  
   - Durchschnittsgeschwindigkeit  
3. Charts aktualisieren sich automatisch während der Simulation.  
4. Simulation pausieren, um Daten genauer zu analysieren.

### 4.4 Control Traffic Lights

1. Kreuzung auf der Karte auswählen.  
2. **Traffic Light Signal (TLS)** Phasen prüfen.  
3. Optional: Phasendauer anpassen (falls aktiviert).  
4. Fahrzeuge reagieren in Echtzeit auf Ampeländerungen.

### 4.5 Inject Test Traffic

1. **Traffic Injection Panel** öffnen.  
2. Fahrzeugtyp und Menge auswählen.  
3. **Inject** klicken → Fahrzeuge werden sofort hinzugefügt.

### 4.6 Export Data

1. **Export Panel** öffnen.  
2. Export-Format wählen:  
   - **PDF:** Charts + Snapshots  
   - **CSV:** Rohdaten  
3. **Export** klicken, um die Datei zu speichern.

### 4.7 Switch GUI Theme

1. **Settings** öffnen.  
2. Gewünschtes **AtlantaFX Theme** auswählen.  
3. Das Interface aktualisiert sich sofort.

---

## 5. Quick Tips

- Filter kombinieren, um gezielt Fahrzeuge anzuzeigen.  
- Simulationsergebnisse regelmäßig exportieren.  
- Simulation pausieren, um Charts und Daten im Detail zu prüfen.  
- Zoom & Pan für große Karten verwenden.  
- Verschachtelte Filtergruppen ermöglichen komplexe Abfragen ohne Änderungen am Code.

---

## 6. Future Features

- **3D Map Visualization:** Immersive 3D-Kartenansicht der Verkehrssimulation.  
- **KI-basierte adaptive Ampeln:** Intelligente Ampelsteuerung basierend auf Verkehrsdaten.

