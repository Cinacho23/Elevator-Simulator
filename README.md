# SYSC3303_A3-5

<ins>Detailed set up and test instructions.</ins>

Download the Source Code

Install Java Development Kit (JDK)

Install JUnit and Mockito 3.8 (for tests)

  - org.junit.jupiter:junit-jupiter:5.9.0

  - org.mockito:mockito-junit-jupiter:3.8.0

Compile the Code

Run Scheduler.java

  After execution, the GUI should be displayed
  
Run ElevatorStart.java

Run FloorStart.java


<ins>Iteration 5</ins>

Anand Balaram 101217776 Changed time format of program, made the Scheduler tell the Floor which Elevator arrived and wrote code to display end of program time and number of Elevator movements

Alan Tang 101182160 Transient fault bugfixing

Antonio Cinotti Ballarte 101181965 Created the GUI

Raaghavan Pushpanathan 101117063  Handled the logic of the Scheduler selecting an elevator

Aziz Hamad 101232108 Tried to complete the capacity logic 

<ins>Iteration 4</ins>

Anand Balaram 101217776 Rewrote/fixed code to get complete iteration 3 functionality

Alan Tang 101182160 Wrote fault handling code

Raaghavan Pushpanathan 101117063 JUnit Testing

Antonio Cinotti Ballarte 101181965 Created UML class diagram and sequence diagram

Aziz Hamad 101232108 Junit Testing

<ins>Iteration 3</ins>

Alan Tang 101182160 Responsible for implementing UDP to start programs separately and connect sockets with a changeable number of floors/elevators. Updating Scheduler State Machine Diagram

Anand Balaram 101217776 Responsible for implementing RPC to connect Elevators, Floors and Scheduler. Worked on part of Scheduler logic

Antonio Cinotti Ballarte 101181965 Responsible for implementing the put/get buffer helper methods, implemented parts of scheduling logic and communication

Raaghavan Pushpanathan 101117063 Responsible for updating diagrams

aziz hamad 101232108 resposible for all the Junit testings

Tests included outside of project in a seperate zip because of IDE issues

To run the program:

First run Scheduler

Then run FloorStart and ElevatorStart

<ins>Iteration 2</ins>

Anand Balaram 101217776 Responsible for Elevator state machine diagram and fixing Requests class

Alan Tang 101182160 Responsible for Scheduler state machine diagram

Antonio Cinotti Ballarte 101181965 Responsible for Notification system, Implementing Elevator states and some of Scheduler states.

Aziz Hamad 101232108 Responsible for some of the schedular states, added JavaDocs for the whole program, fixed the time mistake we had to meet the required format.

Raaghavan Pushpanathan 101117063 Responsible for JUnit Testing

Program can be run by running SystemStart.java

<ins>Iteration 1</ins>

Anand Balaram 101217776 Responsible for Scheduler class

Aziz Hamad 101232108 Responsible for Elevator class

Raaghavan Pushpanathan 101117063 Responsible for Floor class

Alan Tang 101182160 Responsible for starting the program and parsing files in Floor class

Antonio Cinotti Ballarte 101181965 Responsible for UML class and sequence diagrams

Program can be run by running SystemStart.java with a path to a text file for input.
Example "TestInput.txt" included in src folder
