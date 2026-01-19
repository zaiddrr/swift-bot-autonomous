import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;
import swiftbot.Button;
import swiftbot.SwiftBotAPI;
import swiftbot.Underlight;

public class Main {

    private static boolean shouldExit = false;
    private static boolean canPressY = true;
    private static boolean canPressX = true;
    private static SwiftBotAPI API = new SwiftBotAPI();
    private static ArrayList<String> logData = new ArrayList<>();
    private static final String logFilePath = "/home/pi/Documents/Temporary/log.txt"; //location of all the data 

    public static void main(String[] args) {
        System.out.println("WELCOME");

        API.enableButton(Button.Y, () -> {
            if (!canPressY) return;
            System.out.println("Button Y Pressed.");
            scanQr();
        });

        API.enableButton(Button.X, () -> {
            if (!canPressX) return;
            System.out.println("Button X Pressed.");
            shouldExit = true;
        }); 

        scanQr();
    }

    private static void scanQr() {
        Scanner scanner = new Scanner(System.in); //initialise scanner for input
        System.out.println("Scan a QR Code");
        
        System.out.println("Scanning QR Code in 5 seconds...");

        try {
            Thread.sleep(5000);
            BufferedImage img = API.getQRImage();
            String qr = API.decodeQRImage(img);
            if (qr.isEmpty()) {
                System.out.println("No QR Code has been found. Please try again.");
                handleButtonOptions();
                return;
            }
            System.out.println("QR Code scanned successfully. Value: " + qr);

            String[] values = qr.split(":"); //split decoded string(QR code) into the two values, colour & decimal.
            if (values.length != 2) {
                System.out.println("Invalid QR Code. Please try again.");
                handleButtonOptions();
                return;
            }

            int decimal = Integer.parseInt(values[0]);
            String color = values[1].toLowerCase(); //Parses decimal value from QR code & then gets the colour value & puts it in lowercase.

            if (decimal < 0 || decimal > 100 || !isValidColor(color)) {
                System.out.println("Invalid input values. Please try again.");
                handleButtonOptions();
                return; //ensures the colour & numbers are valid.
            }

            String binary = toBinary(decimal);
            int octal = toOctal(decimal);
            String hex = toHex(decimal);

            int[] rgbValues = getColorRGB(color); //Used to get RGB values for specified colour
            int speed = calculateSpeed(octal); //speed calculated based on the octal value

            logData.add("QR Code: " + qr);
            logData.add("Decimal: " + decimal);
            logData.add("Binary: " + binary);
            logData.add("Octal: " + octal);
            logData.add("Hexadecimal: " + hex);
            logData.add("Speed: " + speed);

            executeMovement(binary, speed, hex.length(), rgbValues); //based on decimal value

            logToFile(logFilePath);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
    

    private static boolean isValidColor(String color) {
        return color.equals("red") || color.equals("green") || color.equals("blue") || color.equals("white");
    } 

    
    private static String toBinary(int decimal) {
        StringBuilder binary = new StringBuilder(); //initialises empty stringbuilder to build the binary string
        while (decimal > 0) {
            binary.insert(0, decimal % 2); //inserts remainder of decimal divided by 2 at the beginning of the string
            decimal /= 2; 
        }
        return binary.toString(); //Converts Stringbuilder to string and returns it
    }

    private static int toOctal(int decimal) {
        int octal = 0, placeValue = 1;
        while (decimal > 0) {
            octal += (decimal % 8) * placeValue; //converts to octal value
            decimal /= 8;
            placeValue *= 10;
        }
        return octal;
    }

    private static String toHex(int decimal) {
        StringBuilder hex = new StringBuilder();
        while (decimal > 0) {
            int remainder = decimal % 16; //converts to hex value
            hex.insert(0, Integer.toHexString(remainder));
            decimal /= 16;
        }
        return hex.toString();
    }
    

    private static int calculateSpeed(int octal) {
        int speed = octal < 50 ? octal + 50 : octal;
        return Math.min(speed, 100); 
    }

    private static int[] getColorRGB(String color) {
        switch (color) {
            case "red":
                return new int[]{255, 0, 0};
            case "blue":
                return new int[]{0, 255, 0};
            case "green":
                return new int[]{0, 0, 255};
            case "white":
                return new int[]{255, 255, 255};
            default:
                return new int[]{0, 0, 0}; // Default to black if colour is invalid
        }
    }

    private static void blinkUnderlights(int[] rgbValues) {
        try {
            API.fillUnderlights(rgbValues);
            Thread.sleep(1000);
            API.disableUnderlights();
            Thread.sleep(1000);
            API.fillUnderlights(rgbValues);
            Thread.sleep(1000);
            API.disableUnderlights();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private static void moveForward(int speed, int duration) {
        API.move(speed, speed, duration);
    }

    private static void turnClockwise() {
        API.move(50, -50, 500);
    }

    private static void turnAntiClockwise() {
        API.move(-50, 50, 500);
    }

    private static void executeMovement(String binary, int speed, int hexLength, int[] rgbValues) {
        char[] binaryArray = binary.toCharArray();
        int duration = hexLength == 1 ? 1000 : 2000; //Determines if it moves 1sec or 2 based on the hexadec value.

        blinkUnderlights(rgbValues);

        LocalTime startTime = LocalTime.now();
        logData.add("Start Time: " + startTime.format(DateTimeFormatter.ofPattern("HH:mm:ss")));

        for (int i = binaryArray.length - 1; i >= 0; i--) {
            if (binaryArray[i] == '1') {
                moveForward(speed, duration);
                turnClockwise(); //move forward & turn clockwise for 1 second if the binary digit is 1
            } else {
                moveForward(speed, duration);
                turnAntiClockwise(); //move forward & turn clockwise for 2 seconds if the binary digit is 0
            }
        }

        LocalTime endTime = LocalTime.now();
        logData.add("End Time: " + endTime.format(DateTimeFormatter.ofPattern("HH:mm:ss")));

        blinkUnderlights(rgbValues);
    }

    private static void logToFile(String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            for (String log : logData) {
                writer.write(log);
                writer.newLine();
            }
            logData.clear();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleButtonOptions() {
        System.out.println("Press Y to scan another QR code or X to exit.");
        canPressY = true;
        canPressX = true;
        while (!shouldExit) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        System.out.println("Exiting...");
        System.exit(0);
    }
}


