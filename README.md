# wheather-aurdino-java
java swing gui conterlling an aurdino wheather system 
This project is a weather station built from two parts. An Arduino Uno circuit, built and tested in the Wokwi simulator, measures temperature, humidity and rain level. A Java desktop application shows the same data on a monitoring dashboard.
Hardware (Arduino and Wokwi)
•	A DHT22 sensor on pin D6 measures temperature and humidity.
•	A rain sensor on analog pin A0 gives a value from 0 to 1023. A lower value means wetter. In Wokwi a potentiometer simulates it.
•	A 16x2 I2C LCD shows the temperature, humidity and rain status.
•	Three LEDs (red on D10, yellow on D9, green on D8) show the rain level.
Arduino logic
Every 2 seconds the Arduino reads the sensors. It classifies rain as HEAVY below 300 (red LED), LIGHT from 300 to 699 (yellow LED), and NONE at 700 or above (green LED). It updates the LCD and sends one line over serial in the format  TEMP:24.0,HUM:40.0,RAIN:HEAVY,RAW:0 . If the DHT22 fails to respond, it sends  ERROR:SENSOR . It also accepts three serial commands:  LED:ON  and  LED:OFF  for manual control, and  MODE:AUTO  to return to rain-based control.
Java application
The Java app (Swing) mimics the system on screen. Sliders simulate temperature, humidity and the rain sensor. The app shows an LCD panel and three LEDs, and it keeps a serial-style log in the same format as the Arduino. It has LED ON, LED OFF and AUTO MODE buttons, and a checkbox to simulate a DHT22 failure. It follows the same rules as the Arduino code, so the app behaves like the real system.
Demonstration
Move the rain slider across the thresholds to see the LED change from red to yellow to green. Use the buttons to switch between manual and automatic control. Tick the fault checkbox to show the error handling.
Limitation
Wokwi can’t connect to a real COM port, so the Java app is not linked live to the Arduino. It uses the same protocol, so it could connect to real hardware by reading the serial port with a library such as jSerialComm.
