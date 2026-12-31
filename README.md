# MediCore | Hospital & Clinical Operations Suite

MediCore is a Java-based desktop application concept for coordinating essential hospital workflows through a unified graphical interface.

## Modules
- **Dashboard:** operational overview, quick actions and hospital activity.
- **Emergency:** patient registration, severity-based priority queue and doctor dispatch simulation.
- **Pharmacy:** medicine catalogue, stock dispensing, low-stock and near-expiry watchlists.
- **Billing:** patient bill generation, revenue totals and department-wise patient statistics.
- **Doctors:** clinical roster and live availability status.

## Technology
- Java
- Java Swing / AWT
- Java Collections Framework (`List`, `Map`, `PriorityQueue`)
- Java Multithreading (`Thread`)
- Java Stream API
- Lambda expressions and `Comparator`

## Requirements
- JDK 8 or later
- No external libraries required

## Run
From the project root:

```bash
javac -encoding UTF-8 -d out src/Main.java
java -cp out Main
```

## Notes
- The application currently uses in-memory demonstration data. Data is reset when the application closes.
- Doctor treatment is simulated using worker threads; it is not connected to real clinical systems.
- This project is an educational software demonstration and must not be used for real patient care or clinical decisions.
