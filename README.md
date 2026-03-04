# SwiftBot Controller

A Java application for controlling a SwiftBot robot on a Raspberry Pi. Reads hexadecimal instruction strings and translates them into motor commands dispatched via the SwiftBot API.

Built as a first-year practical assignment at Brunel University London.

## How it works

Instructions are passed as hex strings. Each byte encodes two values:

- **High nibble** — decoded to binary, mapped to a direction (forward, backward, left, right)
- **Low nibble** — decoded to octal, mapped to a motor speed value

The application validates each instruction string before anything reaches the hardware. Malformed input — wrong length, invalid characters, out-of-range values — is rejected at the validation stage and never passed to the motor controller.

Additional features:
- **Underlighting** — LEDs respond to the current movement state
- **Camera** — captures images at configurable intervals during a run
- **Telemetry logging** — writes decoded instructions, motor state, and timestamps to a local file via `BufferedWriter` for post-run review

## Stack

- **Language:** Java (JDK 17+)
- **Hardware:** Raspberry Pi 4, SwiftBot kit
- **API:** SwiftBot API v5.1.0
- **Concepts:** bitwise operations, file I/O, event-driven input handling

## Setup

Requires a physical SwiftBot connected to a Raspberry Pi.

```bash
# Clone
git clone https://github.com/zaiddrr/swift-bot-autonomous.git

# Compile (SwiftBotAPI-5.1.0.jar must be in lib/)
javac -cp .:lib/SwiftBotAPI-5.1.0.jar src/Main.java

# Run
java -cp .:lib/SwiftBotAPI-5.1.0.jar Main
```