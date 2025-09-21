Cassandra Concurrent Query
This project is a simple Maven application that demonstrates how to perform 1000 concurrent read requests against a Cassandra database using the DataStax Java driver.

Prerequisites
Java Development Kit (JDK) 11 or higher

Apache Maven

A running Cassandra instance with the my_keyspace.my_data_table table and some data. You can use the generate_data.py script to populate it.
Cassandra Concurrent Query
This project is a simple Maven application that demonstrates how to perform 1000 concurrent read requests against a Cassandra database using the DataStax Java driver.

Prerequisites
Java Development Kit (JDK) 11 or higher

Apache Maven

A running Cassandra instance with the my_keyspace.my_data_table table and some data. You can use the generate_data.py script to populate it.

VS Code Extensions
For an optimal development experience in VS Code, I highly recommend installing the Extension Pack for Java.  This single pack includes several essential extensions:

Language Support for Java™ by Red Hat: Provides IntelliSense, code completion, and refactoring.

Debugger for Java: A lightweight Java debugger.

Maven for Java: Manages Maven projects, dependencies, and build commands directly within VS Code.

Project Manager for Java: Helps you manage projects and their dependencies.

Test Runner for Java: Provides a test explorer and runs your JUnit/TestNG tests.

To install, simply open the Extensions view (Ctrl+Shift+X) and search for "Extension Pack for Java".

Project Setup
Clone this repository or create the file structure manually.

Place the pom.xml in the project's root directory.

Place the CassandraConcurrentQuery.java file in src/main/java/com/example/.

Configuration
Before running, you may need to update the Cassandra connection details in src/main/java/com/example/CassandraConcurrentQuery.java:

private static final String CONTACT_POINT = "127.0.0.1";
private static final String KEYSPACE = "my_keyspace";
// ...

Building and Running
Build the project:
Open a terminal in the project's root directory and run the following Maven command to compile the code and create a single executable JAR file with all dependencies.

mvn clean package

Run the application:
After a successful build, a target/cassandra-query-1.0-SNAPSHOT-jar-with-dependencies.jar file will be created. Run it from the terminal:

java -jar target/cassandra-query-1.0-SNAPSHOT-jar-with-dependencies.jar

The application will then connect to Cassandra, execute 1000 queries concurrently, and report the total time and number of successful queries.
VS Code Extensions
For an optimal development experience in VS Code, I highly recommend installing the Extension Pack for Java.  This single pack includes several essential extensions:

Language Support for Java™ by Red Hat: Provides IntelliSense, code completion, and refactoring.

Debugger for Java: A lightweight Java debugger.

Maven for Java: Manages Maven projects, dependencies, and build commands directly within VS Code.

Project Manager for Java: Helps you manage projects and their dependencies.

Test Runner for Java: Provides a test explorer and runs your JUnit/TestNG tests.

To install, simply open the Extensions view (Ctrl+Shift+X) and search for "Extension Pack for Java".

Project Setup
Clone this repository or create the file structure manually.

Place the pom.xml in the project's root directory.

Place the CassandraConcurrentQuery.java file in src/main/java/com/example/.

Configuration
Before running, you may need to update the Cassandra connection details in src/main/java/com/example/CassandraConcurrentQuery.java:

private static final String CONTACT_POINT = "127.0.0.1";
private static final String KEYSPACE = "my_keyspace";
// ...

Building and Running
Build the project:
Open a terminal in the project's root directory and run the following Maven command to compile the code and create a single executable JAR file with all dependencies.

mvn clean package

Run the application:
After a successful build, a target/cassandra-query-1.0-SNAPSHOT-jar-with-dependencies.jar file will be created. Run it from the terminal:

java -jar target/cassandra-query-1.0-SNAPSHOT-jar-with-dependencies.jar

The application will then connect to Cassandra, execute 1000 queries concurrently, and report the total time and number of successful queries.