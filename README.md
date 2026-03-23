# LegalConnect

**LegalConnect — Where Clients and Lawyers Connect**

[cite_start]LegalConnect is a transparent and structured digital platform designed to bridge the gap between individuals in need of legal assistance and verified legal professionals[cite: 61, 63]. [cite_start]Built with **Kotlin** in **Android Studio**, the application provides a unified ecosystem where clients can post legal issues and connect with verified lawyers or law students seeking meaningful case experience[cite: 74, 88].

---

## 🚀 Key Features

* [cite_start]**Verified Multi-Role Registration**: Tailored onboarding for Clients, Lawyers, and Law Students to ensure authenticity[cite: 74, 106].
* [cite_start]**Structured Case-Matching**: Connects clients with suitable legal professionals based on expertise and case type[cite: 75, 173].
* [cite_start]**Secure Document Management**: A centralized system for uploading and organizing legal records and hearing timelines[cite: 76, 82].
* [cite_start]**Legal Text Simplification**: Provides simplified summaries of complex legal documents to enhance legal literacy[cite: 77, 82].
* [cite_start]**Role-Based Access Control (RBAC)**: Ensures privacy and secure communication through defined user permissions[cite: 79, 83].
* [cite_start]**Handshake Protocol**: A dedicated feature for clients to compare lawyer profiles and finalize representation[cite: 192, 197].

---

## 🛠️ Technical Architecture

### Tech Stack
* [cite_start]**Language**: Kotlin[cite: 451].
* [cite_start]**IDE**: Android Studio[cite: 451].
* [cite_start]**Architecture**: MVVM with Repository Pattern[cite: 452].
* [cite_start]**Database**: Android Room Persistence Library[cite: 449].

### Data Layer Structure
The project utilizes the following core components in the `data` package:
* [cite_start]**UserEntity & UserDao**: Manages identity and role-specific data for Clients, Lawyers, and Law Students[cite: 427].
* [cite_start]**CaseEntity & CaseDao**: Represents the central node for case metadata, titles, types, and budgets[cite: 429, 430].
* [cite_start]**LeadEntity & LeadDao**: Facilitates matching by tracking applications made by professionals to specific cases[cite: 431].
* [cite_start]**LegalRepository**: The single source of truth coordinating between DAOs and the UI[cite: 432].

---

## 📱 User Modules

### 1. Client Dashboard
* [cite_start]Post legal cases with descriptions, types, and budgets[cite: 132, 164].
* [cite_start]Search and filter lawyers by expertise and experience[cite: 133, 172].
* [cite_start]Manage active case listings and finalize representation[cite: 134, 183].

### 2. Lawyer Dashboard
* [cite_start]Browse available cases and manage active client consultations[cite: 139, 140].
* [cite_start]Track case timelines and maintain professional profile details[cite: 142, 207].
* [cite_start]Submit Bar Council ID and experience for platform verification[cite: 118, 119].

### 3. Law Student Dashboard
* [cite_start]Request to assist verified lawyers on active cases to gain real-world experience[cite: 154].
* [cite_start]View ongoing case details and participate in legal document handling[cite: 152].

### 4. Admin Dashboard
* [cite_start]Verify professional credentials (Bar IDs and Student IDs)[cite: 158, 159].
* [cite_start]Approve or reject users to maintain the authenticity of the platform[cite: 160, 162].

---

## 📂 Project Structure

```text
app/src/main/java/com/legalconnect/
├── data/
│   ├── CaseDao.kt           # Case data access object
│   ├── CaseEntity.kt        # Case table definition
│   ├── LeadDao.kt           # Lead/Application data access object
│   ├── LeadEntity.kt        # Lead/Application table definition
│   ├── LegalDatabase.kt     # Main Room database entry point
│   ├── LegalRepository.kt   # Repository pattern implementation
│   ├── UserDao.kt           # User data access object
│   └── UserEntity.kt        # User/Profile table definition
