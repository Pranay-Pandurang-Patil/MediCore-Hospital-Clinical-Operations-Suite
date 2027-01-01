<div align="center">

# MediCore — Hospital & Clinical Operations Suite

**A unified Java Swing desktop application for streamlining core hospital workflows, emergency prioritization, pharmacy inventory, and clinical billing.**

[![Java](https://img.shields.io/badge/Java-Core%20%7C%20Swing-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![GUI](https://img.shields.io/badge/GUI-Java%20Swing-007396?style=flat-square)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![Architecture](https://img.shields.io/badge/Data%20Layer-In--Memory-4B5563?style=flat-square)](#current-status--limitations)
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
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Compilation & Execution (Windows CMD)](#compilation--execution-windows-cmd)
- [Application Modules](#application-modules)
- [Key Java Concepts Demonstrated](#key-java-concepts-demonstrated)
- [Current Status & Limitations](#current-status--limitations)
- [Future Enhancements](#future-enhancements)
- [Contributing](#contributing)
- [License](#license)
- [Author](#author)

---

## Project Overview

**MediCore** is a desktop-based hospital and clinical operations management suite built entirely with standard Java technologies. Designed to run without external frameworks or database servers, it provides a centralized **Java Swing** graphical user interface for coordinating emergency intake, patient registration, doctor task handling, pharmacy inventory monitoring, billing, and operational statistics.

All application state is managed in memory using the **Java Collections Framework**, with concurrent clinical task simulation/handling powered by **Java Multithreading** and data filtering/aggregation implemented via the **Java Stream API**, **Lambda Expressions**, and **Comparator**.

---

## Problem Statement & Objectives

### Problem Statement
Small clinics and training environments often manage emergency intake, outpatient allocation, pharmacy stock, and billing across disconnected spreadsheets or manual logs. This fragmentation increases the risk of delayed emergency prioritization, overlooked low-stock or expiring medicines, and inconsistent discharge accounting.

### Key Objectives
- **Centralize clinical operations** within a single, responsive desktop GUI.
- **Prioritize critical cases** using structured emergency handling and comparator-based ordering.
- **Coordinate concurrent workflows** across doctors and departments using Java threads.
- **Improve pharmacy visibility** through real-time low-stock and expiry monitoring.
- **Simplify billing and reporting** by tracking patient charges, discharged records, and aggregate hospital statistics.
- **Demonstrate clean core Java engineering** without reliance on third-party libraries or external runtimes.

---

## Core Features

| Domain | Description |
| :--- | :--- |
| **Emergency Management** | Dedicated intake and priority-based handling so critical cases are surfaced ahead of routine requests. |
| **Patient Registration** | Captures patient details and handles allocation to appropriate clinical departments. |
| **Doctor Coordination** | Supports concurrent task handling to model multiple clinical activities running simultaneously. |
| **Pharmacy Inventory** | Monitors available medicine stock levels across the clinic inventory. |
| **Low-Stock & Expiry Tracking** | Flags medicines falling below stock thresholds or approaching expiry dates for timely restocking. |
| **Billing & Revenue** | Tracks patient billing amounts and consolidates overall operational revenue. |
| **Discharged Records & Statistics** | Maintains records of discharged patients and computes summary hospital metrics in real time. |

---

## Technology Stack

MediCore is built exclusively on the standard Java Development Kit (JDK) with zero external dependencies:

| Technology | Role in MediCore |
| :--- | :--- |
| **Java** | Core programming language and object-oriented domain modeling. |
| **Java Swing** | Builds the desktop graphical user interface, navigation layout, forms, tables, and dialogs. |
| **Java Collections Framework** | Manages in-memory data structures for patients, emergency queues, doctors, medicines, billing, and discharge records. |
| **Java Multithreading** | Enables concurrent execution of doctor coordination and background clinical tasks without blocking the UI thread. |
| **Java Stream API** | Powers concise filtering, searching, sorting, and statistical aggregation across operational collections. |
| **Lambda Expressions** | Provides clean functional syntax for Swing event listeners, stream predicates, and custom sorting rules. |
| **Comparator** | Defines custom ordering logic for emergency priority handling, stock sorting, and record ranking. |

---

## Application Architecture

MediCore follows a self-contained, single-process desktop architecture organized around `src/Main.java`:

```text
+------------------------------------------------------------------+
|                   Java Swing Presentation Layer                  |
|   Navigation | Forms | Tables | Status Views | Event Listeners   |
+------------------------------------------------------------------+
                                 |
                                 v
+------------------------------------------------------------------+
|                 Application Logic & Concurrency                  |
|  Priority Ordering (Comparator) | Stream API & Lambdas | Threads |
+------------------------------------------------------------------+
                                 |
                                 v
+------------------------------------------------------------------+
|                  In-Memory Data Layer (Collections)              |
|  Patients | Emergency Queue | Doctors | Pharmacy | Billing/Stats |
+------------------------------------------------------------------+
