# Online Course Registration System

A Java Swing desktop application built to streamline university course registration, section management, study plan approvals, and automated waitlist handling using clean Object-Oriented Design principles.

## Group Members
- **Saifullah** — 25P-0690
- **Naqeebullah** — 25P-0660

---

## Overview

Manual course registration often leads to long queues, misplaced add/drop forms, timetable clashes, and accidental over-enrollment. This application provides a structured, role-based desktop interface where:
- **Registrars** can create, view, update, and delete course sections, seat limits, and registration deadlines.
- **Students** can browse available sections, register or drop courses within active deadlines, receive automatic waitlist promotions, and download formatted registration slips.
- **Advisors** can review and approve or reject student study plans.

---

## Key Features

- **Full Section CRUD Management:** Create, Read, Update, and Delete course sections with live seat and waitlist counters displayed in an interactive table.
- **Student Management:** Add or remove student profiles along with their completed prerequisite courses directly through the GUI.
- **Smart Enrollment Validation:**
  - Blocks registration if required prerequisites have not been completed.
  - Prevents timetable clashes across overlapping class slots.
  - Enforces active registration and drop deadlines.
- **Automated FIFO Waiting List:** Queues students when a section reaches full capacity and automatically promotes and notifies the first student in line whenever a registered student drops the course.
- **Downloadable Registration Slips:** Generates a formatted `.txt` registration slip summarizing the student's active courses, waitlist status, and advisor approval state.
- **Strict Input Validation:** Rejects blank fields, duplicate IDs, non-positive seat capacities, and impossible calendar dates (such as `2026-02-45`).

---

## Architecture & Design Principles

The codebase is organized into focused classes following a layered separation of concerns and SOLID principles:

| File | Responsibility | Design Principle |
| :--- | :--- | :--- |
| `User.java` | Abstract base class defining shared user identity attributes | Inheritance & Abstraction |
| `Student.java` | Extends `User`; tracks completed courses and study plan status | Inheritance & SRP |
| `Section.java` | Manages section details, private seat counters, and FIFO waiting list | Single Responsibility (SRP) & Information Hiding |
| `Registration.java` | Tracks student enrollment lifecycle states (`REGISTERED`, `WAITLISTED`, `DROPPED`) | Single Responsibility (SRP) |
| `EnrollmentRule.java` | Interface defining pluggable enrollment validation checks | Open/Closed Principle (OCP) |
| `PrerequisiteRule.java` | Validates prerequisite course completion | Open/Closed Principle (OCP) |
| `ClashRule.java` | Detects overlapping class time slots | Open/Closed Principle (OCP) |
| `RegistrationSystem.java` | Coordinates CRUD storage, rule validation, registration, drops, and slips | Business Logic Layer |
| `CourseRegistrationApp.java` | Java Swing graphical user interface and input validation | Presentation Layer |

---

## How to Compile & Run

### Prerequisites
- Java Development Kit (**JDK 11** or higher)

### Steps
1. Clone the repository:
   ```bash
   git clone [https://github.com/SAIFYhere/Course-Registration-System-SDA.git](https://github.com/SAIFYhere/Course-Registration-System-SDA.git)
   cd Course-Registration-System-SDA
