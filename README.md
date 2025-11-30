# Student Management Portal

A comprehensive Java Swing-based student management system with MySQL database integration.

## Features

- **Admin Panel**: Complete administrative control over student records
- **Student Registration**: Online registration forms for new students
- **Admission Management**: Track and manage student admissions
- **Event Registration**: Register students for various events
- **Exam Fee Management**: Handle examination fee payments
- **Workshop Registration**: Manage workshop enrollments
- **Database Integration**: MySQL backend for data persistence

## Technology Stack

- **Frontend**: Java Swing (GUI)
- **Backend**: Java
- **Database**: MySQL
- **JDBC Driver**: MySQL Connector/J 8.4.0

## Project Structure

```
├── form.java                    # Main application file with all GUI components
├── DatabaseUtil.java            # Database utility class
├── DatabaseUtilStore.java       # Database utility for store operations
├── registration.sql             # Database schema for registrations
├── store.sql                    # Database schema for store operations
├── mysql-connector-j-8.4.0.jar  # MySQL JDBC driver
└── README.md                    # This file
```

## Prerequisites

- Java Development Kit (JDK) 8 or higher
- MySQL Server
- MySQL Connector/J 8.4.0 (included)

## Setup Instructions

1. **Database Setup**:
   ```sql
   -- Execute the provided SQL files
   source registration.sql
   source store.sql
   ```

2. **Compile and Run**:
   ```bash
   # Compile the Java files
   javac -cp ".:mysql-connector-j-8.4.0.jar" *.java

   # Run the application
   java -cp ".:mysql-connector-j-8.4.0.jar" form
   ```

## Database Configuration

Update the database connection details in `DatabaseUtil.java` and `DatabaseUtilStore.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/your_database";
private static final String USER = "your_username";
private static final String PASSWORD = "your_password";
```

## Features Overview

### Admin Functions
- View and manage student records
- Monitor registrations and payments
- Generate reports
- Manage events and workshops

### Student Portal
- Registration forms
- Event sign-ups
- Fee payments
- Personal information management

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is open source and available under the MIT License.
