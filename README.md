# Notes Manager (Full-Stack)

A modern, full-stack Notes Manager application featuring a visually appealing UI with folder categorization and drag-and-drop support. This project is built using **React** on the frontend and **Spring Boot** on the backend.

## Features

- **User Authentication**: Secure sign-up and login with password encryption using BCrypt.
- **Personalized Workspaces**: Users can only see and manage their own notes.
- **Folder Management**: Create, view, and delete folders for better organization.
- **Drag and Drop Interface**: Intuitively drag your notes directly into your folders.
- **Visual Design**: The UI implements a rich, soft color palette (Warm Creams & Muted Rose Reds) complete with glassmorphism layout trends and responsive grids. 

## Tech Stack

### Backend
- **Java 21**
- **Spring Boot 3** (Spring Web, Spring Security, Spring Data JPA)
- **H2 Database** (In-memory, persistent schemas enabled)
- **Maven** for Dependency Management

### Frontend
- **React 19**
- **Vite** as a Build Tool
- **Axios** for API calls
- **Native HTML5 Drag and Drop**
- **React Router** for declarative component routing

---

## Running the Application Locally

### Prerequisites
- Java 21+ installed on your machine
- Node.js installed on your machine (if attempting to restart frontend)

### 1. Starting the Backend Server
Open your terminal, navigate to the backend directory, and run the Maven wrapper:

```bash
cd notes-manager-backend
mvn spring-boot:run
```
The backend server will run natively on **http://localhost:8080** and handles all JSON API traffic alongside H2 runtime logs.

### 2. Starting the Frontend Server
Open a second terminal, navigate to the frontend directory, and run the development tool:

```bash
cd notes-manager-frontend
npm install
npm run dev
```
The React frontend will immediately bundle and run (usually on **http://localhost:5175**). Visit that URL in your browser to start writing notes!

---

## API Endpoints

| Method | Endpoint | Description |
| ---- | ---- | ------------ |
| POST | `/api/auth/register` | Register a new user account |
| POST | `/api/auth/login` | Authenticate an account |
| GET | `/api/notes` | Fetch all personal notes |
| POST | `/api/notes` | Create a new note |
| PUT | `/api/notes/{id}` | Update an existing note (or change its `folderId`) |
| DELETE| `/api/notes/{id}` | Delete a note |
| POST | `/api/folders` | Creates a new folder container |
| GET | `/api/folders` | Retrieves all folders for the user |
| DELETE| `/api/folders/{id}` | Deletes the respective folder |
