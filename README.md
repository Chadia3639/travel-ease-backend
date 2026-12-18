# TravelEase Backend

## Student Information

| Field        | Value                   |
|--------------|-------------------------|
| Name         | Uwamahoro Rwema Chadia  |
| Student ID   | 26752                   |
| Project Name | TravelEase     |

## What this project is

A REST API for a travel agency management system built with Spring Boot. It handles travel interests, agency branches, travel agents, travelers, trip plans, trip expenses, and a dashboard summary.

TravelEase helps travelers plan personilezed trips in Rwanda. A  traveler opens a trip plan prepared by travel agent who works in one agency branch and specialises in travel interests such as adventure or culture. A trip plan moves from DRAFTED to FINALIZED and ends TRAVELLED or ABANDONED. After the trip is travelled, the traveler logs trip expenses. 

Backend Repository
https://github.com/Chadia3639/travel-ease-backend
<!-- If your backend name is different, replace this link with your real backend link -->

Frontend Repository
https://github.com/Chadia3639/travel-ease-frontend

Technologies used

Technologies
- React + Vite
- React Router
- Axios
- Spring Boot (backend)
- PostgreSQL (database)



1. Create the database

i made sure PostgreSQL is running on my machine, then create the database:

sql
CREATE DATABASE travel_ease_db;

The app uses these connection settings:

- Host: localhost:5432
- Database: travel_ease_db
- Username: postgres
- Password: 1234



Hibernate will created all the tables automatically when the app starts.

### 2. Start the app

On Windows:
mvnw.cmd spring-boot:run

On Mac/Linux:
```bash
./mvnw spring-boot:run
```

Wait until you see `Started TravelEaseApplication` in the console.

The API runs on: `http://localhost:9090/api`

### 3. Test with Postman

Import `travel-ease-midterm.postman_collection.json` into Postman and run the collection in order starting from the `0 Seed data` folder. That folder seeds the database and saves all the IDs as variables automatically. All requests should pass on a fresh empty database.

To run again from scratch: drop and recreate `travel_ease_db`, then restart the app.

## Endpoints

| Resource         | Path                       |
|------------------|----------------------------|
| Travel Interests | `/api/travel-interests`    |
| Agency Branches  | `/api/agency-branches`     |
| Travel Agents    | `/api/travel-agents`       |
| Travelers        | `/api/travelers`           |
| Trip Plans       | `/api/trip-plans`          |
| Trip Expenses    | `/api/trip-expenses`       |
| Dashboard        | `/api/dashboard`           |
| Trip Plan Page   | `/api/trip-plans/page?page=0&size=5&sort=departureDate,desc` |
