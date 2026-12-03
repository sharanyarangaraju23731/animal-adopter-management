# Animal Adoption Management System

A JavaFX desktop application for managing animals, adopters, adoption applications, and animal matching using an Oracle database.

## Features

### Animal Management

- View all animals
- Add new animals
- Edit animal details
- Delete animals
- Track animal type, breed, age, size, temperament, activity level, and status
- Track daily care hours
- Track whether an animal is good with children, house trained, or indoor only

### Adopter Management

- View all adopters
- Add new adopters
- Edit adopter details
- Delete adopters
- Store adopter contact information
- Store preferred animal type and size
- Store preferred activity level and living environment
- Track available care hours, adoption experience, and children
- Support `ANY` preference for animal type and size
- Prevent duplicate adopter email addresses

### Adoption Application Management

- View adoption applications
- Review adoption applications
- Update application status
- Update compatibility score
- Add or edit application remarks
- Supported statuses:
  - `SUBMITTED`
  - `UNDER_REVIEW`
  - `APPROVED`
  - `REJECTED`

### Animal Matching

- Find compatible animals for adopters based on their preferences and care requirements.

## Technologies Used

- Java 21
- JavaFX
- Oracle Database
- JDBC
- Oracle JDBC Driver
- Visual Studio Code
- GitHub

## Project Structure

```text
AnimalAdoptionSystem/
├── src/
│   ├── Main.java
│   └── adoption/
│       ├── dao/
│       ├── exception/
│       ├── model/
│       ├── service/
│       ├── ui/
│       └── util/
├── lib/
│   └── ojdbc11.jar
├── bin/
├── Database.sql
├── run.bat
├── run.sh
├── README.md
└── .gitignore
