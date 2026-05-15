# Library Management System

A robust and user-friendly desktop application built with Java Swing and MySQL, designed to streamline library operations. This system allows librarians to manage their book inventory, handle member registrations, and keep track of book issuing and returns efficiently.

## Features

*   **Dashboard Overview**: A modern tabbed interface allowing quick navigation between different management modules.
*   **Manage Books**: Add new books, update existing book details, delete books, and view the entire library inventory. Tracks title, author, ISBN, and available copies.
*   **Manage Members**: Register new library patrons, update their contact information, and remove members.
*   **Issue and Return Books**: 
    *   Easily issue books to registered members.
    *   Automatically verifies if a book is available and prevents issuing if zero copies are left.
    *   Return books with a single click, automatically increasing the available copies back in the database.
*   **Automatic Database Initialization**: The application intelligently detects if the database and required tables exist, and will automatically build the `library_db` schema upon first launch.

## Tech Stack

*   **Frontend**: Java Swing (GUI)
*   **Backend**: Java 11
*   **Database**: MySQL
*   **Build Tool**: Maven

## Prerequisites

Before running the project, ensure you have the following installed on your machine:

1.  **Java Development Kit (JDK) 11** or higher.
2.  **Apache Maven** (for dependency management and building the project).
3.  **MySQL Server** installed and running on your local machine (default port 3306).

## Database Configuration

The application connects to a local MySQL instance using the following default credentials. You can change these in `src/main/java/com/library/util/DatabaseConnection.java` if your local MySQL setup differs:
*   **Username**: `root`
*   **Password**: `kavya29-`

*Note: You do not need to create the database manually. The application will automatically execute the `schema.sql` file to create the database (`library_db`) and tables on startup.*

## How to Run

### Method 1: Using an IDE (IntelliJ IDEA, Eclipse, VS Code) - Recommended
1. Open your IDE and select **Open** or **Import Project**.
2. Navigate to the project folder and select the `pom.xml` file to open it as a Maven project.
3. Allow the IDE to download the required Maven dependencies (specifically the `mysql-connector-j` driver).
4. Start your local MySQL server.
5. Open `src/main/java/com/library/Main.java` and click the **Run** button.

### Method 2: Using the Command Line
1. Open your terminal or command prompt.
2. Navigate to the root directory of the project (where the `pom.xml` file is located).
3. Compile the code and build the executable JAR file:
   ```bash
   mvn clean package
   ```
4. Run the generated application JAR:
   ```bash
   java -jar target/library-management-system-1.0-SNAPSHOT-jar-with-dependencies.jar
   ```

## Project Structure

```text
src/
├── main/
│   ├── java/com/library/
│   │   ├── dao/           # Data Access Objects (SQL queries)
│   │   ├── model/         # Data Models (Book, Member, Transaction)
│   │   ├── ui/            # Java Swing GUI Panels
│   │   ├── util/          # Database Connection Utility
│   │   └── Main.java      # Application Entry Point
│   └── resources/
│       └── schema.sql     # Database creation scripts
└── pom.xml                # Maven configuration
```
