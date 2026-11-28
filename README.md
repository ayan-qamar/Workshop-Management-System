WORKSHOP MANAGEMENT SYSTEM

Java Swing desktop application for a car workshop, backed by a MySQL database.

Requirements

JDK 17 or newer

MySQL Server 8 (running locally)

MySQL Connector/J jar in the `lib` folder (`lib/mysql-connector-j-26.7.0.jar`)

Setup (IntelliJ)

File > Open, choose the folder that contains `pom.xml`, and let IntelliJ import it as a Maven project.
(If it does not, right-click `pom.xml` > Add as Maven Project.)

Check the folder colours: `src/java` is a Sources Root (blue) and `src/db` is a Resources Root.
If not, right-click the folder > Mark Directory as.

Put the MySQL Connector/J jar in `lib/` (or add it under File > Project Structure > Libraries).

Open `config/database.properties` and enter your MySQL user and password.

Run `src/java/Main.java`.

The database `workshop_db` and all tables are created automatically on first run (`src/db/schema.sql`).

Logins
Admin: `admin` / `admin123` (asks you to change it on first login)

Mechanics: created by the admin in the Mechanics tab

Project structure
```
WorkshopManagementSystem
|-- config/              database settings
|-- lib/                 MySQL driver jar
|-- src
|   |-- db/              schema.sql (database schema)
|   `-- java/
|       |-- Main.java    program entry point
|       |-- connectors/  DatabaseConnector
|       |-- models/      Owner, Car, ServiceRecord, Part, Reminder, User, enums
|       |-- services/    business logic for each module
|       |-- dsa/         LinkedList, LinkedQueue, MinHeap, HashTable
|       |-- algorithms/  MergeSort, BinarySearch, LinearSearch
|       |-- utils/       Validator, Passwords, Session, AppException
|       `-- gui/         screens and components
|           `-- panels/  one screen per module
|-- pom.xml
`-- README.md
```
