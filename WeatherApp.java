import com.fazecast.jSerialComm.SerialPort;
import javax.swing.*;
import java.awt.*;
import java.util.LinkedList;
import java.util.Scanner;

public class WeatherApp extends JFrame {
    private final JComboBox<String> portBox = new JComboBox<>();
    private final JButton refreshBtn = new JButton("Refresh");
    private final JButton connectBtn = new JButton("Connect");
    private final JLabel tempLabel = new JLabel("-- °C", SwingConstants.CENTER);
    private final JLabel humLabel = new JLabel("-- %", SwingConstants.CENTER);
    private final JLabel status = new JLabel("Disconnected");
    private final GraphPanel graph = new GraphPanel();

    private SerialPort port;
    private volatile boolean running = false;

    public WeatherApp() {
        super("Arduino Weather Station");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Port:"));
        top.add(portBox);
        top.add(refreshBtn);
        top.add(connectBtn);
        add(top, BorderLayout.NORTH);

        Font big = new Font("SansSerif", Font.BOLD, 36);
        tempLabel.setFont(big);
        humLabel.setFont(big);
        tempLabel.setBorder(BorderFactory.createTitledBorder("Temperature"));
        humLabel.setBorder(BorderFactory.createTitledBorder("Humidity"));
        JPanel values = new JPanel(new GridLayout(1, 2, 8, 8));
        values.add(tempLabel);
        values.add(humLabel);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.add(values, BorderLayout.NORTH);
        center.add(graph, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> loadPorts());
        connectBtn.addActionListener(e -> toggleConnection());

        loadPorts();
        setSize(620, 460);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadPorts() {
        portBox.removeAllItems();
        for (SerialPort p : SerialPort.getCommPorts())
            portBox.addItem(p.getSystemPortName());
    }

    private void toggleConnection() {
        if (running) { disconnect(); return; }
        String name = (String) portBox.getSelectedItem();
        if (name == null) { status.setText("No port selected"); return; }
        port = SerialPort.getCommPort(name);
        port.setBaudRate(9600);
        port.setComPortTimeouts(SerialPort.TIMEOUT_READ_BLOCKING, 0, 0);
        if (!port.openPort()) { status.setText("Cannot open " + name); return; }
        running = true;
        connectBtn.setText("Disconnect");
        status.setText("Connected to " + name);
        new Thread(this::readLoop, "serial-reader").start();
    }

    private void disconnect() {
        running = false;
        if (port != null) port.closePort();
        connectBtn.setText("Connect");
        status.setText("Disconnected");
    }

    private void readLoop() {
        try (Scanner sc = new Scanner(port.getInputStream())) {
            while (running && sc.hasNextLine()) {
                parse(sc.nextLine().trim());
            }
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> status.setText("Error: " + ex.getMessage()));
        }
        SwingUtilities.invokeLater(() -> { if (running) disconnect(); });
    }

    private void parse(String line) {
        try {
            String[] parts = line.split(";");
            double t = Double.parseDouble(parts[0].substring(2));
            double h = Double.parseDouble(parts[1].substring(2));
            SwingUtilities.invokeLater(() -> {
                tempLabel.setText(String.format("%.1f °C", t));
                humLabel.setText(String.format("%.1f %%", h));
                graph.add(t, h);
            });
        } catch (Exception ignored) { }
    }

    static class GraphPanel extends JPanel {
        private final LinkedList<Double> temps = new LinkedList<>();
        private final LinkedList<Double> hums = new LinkedList<>();
        private static final int MAX = 60;

        GraphPanel() { setBorder(BorderFactory.createTitledBorder("Last readings (red = temp, blue = humidity)")); }

        void add(double t, double h) {
            temps.add(t); hums.add(h);
            if (temps.size() > MAX) { temps.removeFirst(); hums.removeFirst(); }
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            draw(g, temps, Color.RED, -10, 50);
            draw(g, hums, Color.BLUE, 0, 100);
        }

        private void draw(Graphics g, LinkedList<Double> data, Color c, double min, double max) {
            if (data.size() < 2) return;
            int w = getWidth() - 20, h = getHeight() - 40;
            g.setColor(c);
            int prevX = 0, prevY = 0, i = 0;
            for (double v : data) {
                int x = 10 + i * w / (MAX - 1);
                int y = 25 + (int) (h - (v - min) / (max - min) * h);
                if (i > 0) g.drawLine(prevX, prevY, x, y);
                prevX = x; prevY = y; i++;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(WeatherApp::new);
    }
}
