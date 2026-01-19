# SwiftBot Autonomous Navigation System

A Java-based embedded control system for the Raspberry Pi "SwiftBot." This application acts as the robot's central "brain," utilizing custom algorithms to parse hexadecimal instruction sets into precise physical motor movements and sensory feedback.

##  Key Technical Features

* **Hexadecimal Decoding Algorithm:** engineered a custom parser that converts raw Hexadecimal inputs into Binary (for direction) and Octal (for speed) values to determine navigation logic dynamically.
* **Embedded Hardware Control:** Direct integration with the SwiftBot API to manage DC motors, underlighting (LEDs), and camera hardware based on decoded logic.
* **Telemetry Logging:** Implemented a robust `BufferedWriter` file-handling system to capture real-time operational data (timestamps, decision logic, sensor values) to local storage for post-run analysis.
* **Thread Safety:** utilized Java threading (`Thread.sleep`) to manage sensor polling intervals and prevent race conditions during button state handling.

##  Tech Stack

* **Language:** Java (JDK 17+)
* **Hardware:** Raspberry Pi 4 (SwiftBot Kit)
* **Libraries:** SwiftBot API, Java AWT (Image Processing)
* **Concepts:** Bitwise Operations, File I/O, Event-Driven Programming

##  How to Run (Must have Raspberry PI)

1.  **Clone the repository**
    ```bash
    git clone https://github.com/zaiddrr/swift-bot-autonomous
    ```

2.  **Compile the Project**
    Ensure the `SwiftBotAPI-5.1.0.jar` is in your build path.
    ```bash
    javac -cp .:lib/SwiftBotAPI-5.1.0.jar src/Main.java
    ```

3.  **Run the Application**
    ```bash
    java -cp .:lib/SwiftBotAPI-5.1.0.jar Main
    ```