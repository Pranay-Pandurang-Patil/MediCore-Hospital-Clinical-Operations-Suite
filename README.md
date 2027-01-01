<div align="center">

# MediCore — Hospital & Clinical Operations Suite

**A unified Java Swing desktop application for emergency triage, pharmacy inventory monitoring, clinical billing, and doctor roster visibility.**

[![Java](https://img.shields.io/badge/Java-Core%20%7C%20JDK%208%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![GUI](https://img.shields.io/badge/GUI-Java%20Swing-007396?style=flat-square)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![Data Layer](https://img.shields.io/badge/Storage-In--Memory-4B5563?style=flat-square)](#current-implementation-status--limitations)
[![Platform](https://img.shields.io/badge/Platform-Windows%20%7C%20Desktop-0078D6?style=flat-square&logo=windows&logoColor=white)](#installation--setup)
[![Repo](https://img.shields.io/badge/GitHub-MediCore-181717?style=flat-square&logo=github)](https://github.com/Pranay-Pandurang-Patil/MediCore-Hospital-Clinical-Operations-Suite)

</div>

---

## Table of Contents

- [Project Overview](#project-overview)
- [Problem Statement & Objectives](#problem-statement--objectives)
- [Core Features](#core-features)
- [Technology Stack](#technology-stack)
- [Application Architecture](#application-architecture)
- [Project Directory Structure](#project-directory-structure)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Compilation & Execution (Windows CMD)](#compilation--execution-windows-cmd)
- [Application Modules](#application-modules)
- [Key Java Concepts Demonstrated](#key-java-concepts-demonstrated)
- [Current Implementation Status & Limitations](#current-implementation-status--limitations)
- [Future Enhancements](#future-enhancements)
- [Contributing](#contributing)
- [License](#license)
- [Author](#author)

---

## Project Overview

**MediCore** is a standalone desktop application built with **Java** and **Java Swing** that centralizes essential hospital and clinical workflows inside a dark-themed graphical interface (`CardLayout`-based multi-view workspace).

The application operates entirely in memory using the **Java Collections Framework**—seeded with realistic demonstration data on startup—and requires no external databases, frameworks, or third-party dependencies.

---

## Problem Statement & Objectives

### Problem Statement
Disconnected manual logs make it difficult to track incoming emergency severity order, flag low-stock or soon-to-expire medicines, and keep billing records synchronized with patient counts in small clinical setups or learning environments.

### Key Objectives
- Provide a unified, dark-themed **Java Swing** dashboard for core clinical operations.
- Prioritize waiting emergency patients automatically by severity and arrival time using a `PriorityQueue` and `Comparator`.
- Surface pharmacy items that are low in stock (`stock < 10`) or expiring soon (`expiryDays < 30`).
- Record patient bills and dynamically compute total revenue using the **Java Stream API**.
- Display doctor roster availability alongside live operational metrics and a real-time clock.

---

## Core Features

| Feature | Implementation Status | Description |
| :--- | :---: | :--- |
| **Dashboard Overview** | Implemented | Displays animated header banner (`AnimatedBanner`), 4 KPI metric cards (Registered Patients, Triage Queue, Available Doctors, Today's Revenue), clinical activity log, quick-action navigation buttons, and operational snapshot. |
| **Emergency Triage** | Implemented | Lists patients sorted by severity (`CRITICAL` = 1, `URGENT` = 2, `ROUTINE` = 3) and arrival timestamp. Supports registering new patients and treating the next highest-priority patient from the `PriorityQueue`. |
| **Pharmacy Inventory** | Implemented | Displays medicine stock, category, unit price (`₹`), expiry countdown (days), and automated alert labels (`LOW STOCK`, `EXPIRING SOON`, `LOW & EXPIRING`, or `OK`). |
| **Billing & Revenue** | Implemented | Displays recorded bills in a table and allows creating new patient bills via input dialogs, updating total revenue immediately. |
| **Doctor Roster** | Implemented | Displays doctors (`Dr. Sharma`, `Dr. Rao`, `Dr. Mehta`), their assigned departments, and current availability status (`Available`). |
| **Live Clock & Status Pulse** | Implemented | Top bar displays the current date and time refreshed every second via `javax.swing.Timer`, alongside an animated status indicator. |

---

## Technology Stack

| Technology | How It Is Used in `src/Main.java` |
| :--- | :--- |
| **Java (JDK 8+)** | Core object-oriented language powering domain models (`Patient`, `Medicine`, `Bill`, `Doctor`) and application logic. |
| **Java Swing** | Builds the entire UI (`JFrame`, `JPanel`, `CardLayout`, `JTable`, `JButton`, `JOptionPane`, `BoxLayout`, `GridLayout`, `BorderLayout`, custom `Graphics2D` `AnimatedBanner`, and `BasicButtonUI` dark-mode button styling). |
| **Java Collections Framework** | `CopyOnWriteArrayList` (`patients`), `LinkedHashMap` (`inventory`), `ArrayList` (`bills`, `doctors`), `PriorityQueue` (`triage`), and `LinkedHashMap` (`navButtons`). |
| **Java Multithreading & Concurrency** | Uses thread-safe `CopyOnWriteArrayList` for patient records, EDT-safe startup via `SwingUtilities.invokeLater`, and non-blocking `javax.swing.Timer` instances for the live clock, pulse indicator, and banner animation. |
| **Java Stream API** | Filters waiting patients during seeding, counts available doctors, counts pharmacy alerts, calculates total revenue (`mapToDouble(...).sum()`), and sorts the emergency table. |
| **Lambda Expressions** | Powers `ActionListener` button handlers, `Supplier<String>` live metric callbacks, `Comparator` key extractors, timer callbacks, and Stream predicates. |
| **Comparator** | Orders the `triage` `PriorityQueue` and emergency table using `Comparator.comparingInt((Patient p) -> p.severity).thenComparingLong(p -> p.arrival)`. |

---

## Application Architecture

MediCore is organized as a single-file desktop application centered on `src/Main.java`, separating UI shell navigation, page builders, and in-memory data models:

```text
+-----------------------------------------------------------------------+
|                       Main (JFrame + BorderLayout)                    |
|  +-----------------+  +--------------------------------------------+  |
|  |     Sidebar     |  |     Topbar (Title + Live Clock + Status)   |  |
|  |  Navigation     |  +--------------------------------------------+  |
|  |  Buttons        |  |     Content Panel (CardLayout)             |  |
|  |  (CardLayout)   |  |  Dashboard | Emergency | Pharmacy |        |  |
|  |                 |  |  Billing   | Doctors                       |  |
|  +-----------------+  +--------------------------------------------+  |
+-----------------------------------------------------------------------+
                                   |
                                   v
+-----------------------------------------------------------------------+
|                    In-Memory Domain & Data Layer                      |
|  • patients (CopyOnWriteArrayList<Patient>)                           |
|  • triage   (PriorityQueue<Patient> with Comparator)                  |
|  • inventory (LinkedHashMap<String, Medicine>)                        |
|  • bills    (ArrayList<Bill>)                                         |
|  • doctors  (ArrayList<Doctor>)                                       |
+-----------------------------------------------------------------------+
