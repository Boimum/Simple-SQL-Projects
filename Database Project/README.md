How to Run Our Project (how_to_run_en.txt)
Hello! This document provides a step-by-step guide on how to set up and run our "GymDB - Gym Management System" project on your computer.

Project Name: data_proje (GymDB - Gym Management System)
Development Environment: IntelliJ IDEA
Database: Microsoft SQL Server
Build Tool: Apache Maven

1. Prerequisites: Required Software
To run our project smoothly, please ensure you have the following software installed on your system:

Java JDK: Version 17 or newer is recommended. You can use the JDK bundled with IntelliJ IDEA, one suggested by it, or a compatible JDK installed on your system and configured in IntelliJ IDEA. It's important that it's compatible with the Java version specified in our project's pom.xml file.

Apache Maven: Our project includes a Maven Wrapper (mvnw), so it can typically be built and run using mvnw commands from the project root even if Maven isn't installed system-wide. However, having Maven installed generally makes things a bit easier.

Microsoft SQL Server: Version 2019 or newer is recommended (Developer or Express Edition should work).

SQL Server Management Studio (SSMS): For running the database script and inspecting the database.

IntelliJ IDEA: Our project was developed in IntelliJ IDEA, so opening it with this IDE (Community or Ultimate Edition) will provide the most compatible experience.

2. Database Setup
Database Dump File: First, locate the comprehensive .sql file (e.g., Database_Dump_GroupX.sql or a similarly named file) that you will provide with your project submission. This file must contain both the database schema (all CREATE TABLE statements, constraints, etc.) and our test data (approximately 5000+ records). This file should have been generated using SQL Server Management Studio's "Generate Scripts" feature with the "Schema and data" option selected.

Setup with SSMS:

Open SSMS and connect to your SQL Server instance.

Right-click on "Databases," select "New Database...", enter GymDB as the database name, and click "OK" to create it.

After selecting the newly created GymDB database, open the comprehensive .sql file mentioned above in SSMS (File -> Open -> File...) and click "Execute" (or press F5) to run the script.

Java Project Connection Settings:

Ensure the JDBC connection details in our project's src/main/java/com/example/data_proje/util/DBUtil.java (or a similar helper class like DatabaseHelper.java) match your SQL Server setup. This includes the server name, database name (GymDB), and your SQL Server authentication details (username/password or Windows Authentication settings). You may need to edit the connection string in this file according to your setup.

Example JDBC URL: jdbc:sqlserver://localhost\\SQLEXPRESS;databaseName=GymDB;encrypt=true;trustServerCertificate=true; (If using SQL Server Authentication, add user=...;password=...;).

3. Opening and Running the Project in IntelliJ IDEA
Extract the ZIP File: Extract the Project_Source_Code_GroupX.zip file (that we provided) to a folder on your computer.

Open in IntelliJ IDEA: Launch IntelliJ IDEA, and use the "Open" option to select the project folder you just extracted (the one containing the pom.xml file).

Maven Dependencies: IntelliJ IDEA will recognize the project as a Maven project by reading the pom.xml file. The necessary libraries (dependencies) such as JavaFX, the SQL Server JDBC driver (e.g., com.microsoft.sqlserver:mssql-jdbc, org.openjfx:javafx-controls as seen in your project structure) will be downloaded automatically by Maven. If you see a notification in the bottom-right corner or if the Maven panel indicates a synchronization is needed, click "Reload All Maven Projects" (usually a refresh icon in the Maven tab on the right).

Run the Application:

In the Project panel, find the Main.java file located in src/main/java/com/example/data_proje/.

Right-click on the Main.java file and select "Run 'Main.main()'".

A quick note: If IntelliJ IDEA opens an "Edit Configurations..." window on the first run, or if you encounter issues, you can navigate to "Run" -> "Edit Configurations..." from the top menu. Click the "+" button, choose "Application." Ensure that com.example.data_proje.Main is selected as the "Main class," that your project's main module (usually named something like data_proje.main or data_proje) is selected for "Use classpath of module," and that the correct JDK is configured. IntelliJ IDEA usually sets this up correctly automatically based on the pom.xml and project structure.

4. Login Credentials
When you reach our application's Login screen, there are sample usernames and passwords you can use for testing. This information is also listed in the separate "Usernames and Passwords" document (or a README.md-like file) provided with the project submission. The default password for all users is set to pass123.

5. Potential Issues & Tips
Database Connection Error:

Double-check the connection details in your DBUtil.java file (server name, port, database name, username/password).

Ensure your SQL Server service is running and configured to allow TCP/IP connections (you can check this via SQL Server Configuration Manager).

JavaFX / Module Issues (module-info.java):

If you get an error like "JavaFX runtime components are missing," ensure your module-info.java file includes the correct requires javafx.controls;, requires javafx.fxml; etc., for the JavaFX modules. In a Maven project, this is usually handled correctly by the JavaFX dependencies in your pom.xml. If needed, check module settings and dependencies in IntelliJ IDEA under "File" -> "Project Structure" -> "Modules."

Maven Dependencies Not Downloading:

Check your internet connection.

Try "Reloading" the Maven project in IntelliJ IDEA. Sometimes, proxy or firewall settings can prevent Maven from downloading libraries.

We hope you enjoy exploring our project! If you encounter any issues, please let us know.