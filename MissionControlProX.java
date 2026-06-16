import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class MissionControlProX extends JFrame {

    private JSlider payload, fuel, wind, engine, trajectory;

    private JTextArea logArea;
    private JTextArea riskBox;

    private JLabel riskLabel;
    private JLabel efficiencyLabel;
    private JLabel stabilityLabel;
    private JLabel maxRiskLabel;
    private JLabel altitudeLabel;
    private JLabel velocityLabel;
    private JLabel deltaVLabel;
    private JLabel twrLabel;
    private JLabel pressureLabel;
    private JLabel dragLabel;
    private JLabel gyroLabel;
    private JLabel accelLabel;
    private JLabel stateLabel;

    private JPanel riskIndicator;

    private int rocketY = 120;
    private javax.swing.Timer rocketTimer;
    private AnimationPanel animationPanel;

    private List<Integer> riskHistory = new ArrayList<>();
    private Queue<String> alerts = new LinkedList<>();
    private Stack<String> abortLogs = new Stack<>();
    private Map<String, Double> telemetryMap = new HashMap<>();
    private Deque<Double> missionSuccessQueue = new ArrayDeque<>();

    private String flightState = "IDLE";

    private double kalmanAltitude = 0;
    private double kalmanVelocity = 0;

    public MissionControlProX() {

        setTitle("🚀 MISSION CONTROL PRO X - ADVANCED SPACE ANALYTICS");
        setSize(1450, 760);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        getContentPane().setBackground(new Color(8, 8, 15));

        JLabel header = new JLabel(
                "MISSION CONTROL CENTER | REAL-TIME SPACE SYSTEMS ANALYTICS"
        );

        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setForeground(Color.WHITE);
        header.setBounds(250, 10, 1000, 40);
        add(header);

        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(null);
        controlPanel.setBackground(new Color(20, 20, 35));
        controlPanel.setBounds(20, 70, 330, 620);
        add(controlPanel);

        payload = createSlider(controlPanel, "Payload Mass (kg)", 50);
        fuel = createSlider(controlPanel, "Fuel Level (%)", 140);
        wind = createSlider(controlPanel, "Wind Pressure (m/s)", 230);
        engine = createSlider(controlPanel, "Engine Health (%)", 320);
        trajectory = createSlider(controlPanel, "Orbital Stability (index)", 410);

        JButton runBtn = new JButton("RUN FULL SIMULATION");
        runBtn.setBounds(60, 510, 210, 35);
        runBtn.setBackground(Color.GRAY);
        runBtn.setForeground(Color.WHITE);
        controlPanel.add(runBtn);

        JButton abortBtn = new JButton("ABORT MISSION");
        abortBtn.setBounds(60, 555, 210, 32);
        abortBtn.setBackground(Color.RED);
        abortBtn.setForeground(Color.WHITE);
        controlPanel.add(abortBtn);

        JPanel telemetryPanel = new JPanel();
        telemetryPanel.setLayout(null);
        telemetryPanel.setBackground(new Color(20, 20, 35));
        telemetryPanel.setBounds(370, 70, 580, 620);
        add(telemetryPanel);

        JLabel telemetryTitle = new JLabel(
                "LIVE TELEMETRY & AEROSPACE ANALYTICS"
        );

        telemetryTitle.setForeground(Color.WHITE);
        telemetryTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        telemetryTitle.setBounds(130, 10, 400, 25);
        telemetryPanel.add(telemetryTitle);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(new Color(5, 5, 10));
        logArea.setForeground(Color.GREEN);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBounds(20, 45, 540, 370);
        telemetryPanel.add(scrollPane);

        animationPanel = new AnimationPanel();
        animationPanel.setBounds(20,430,540,170);
        telemetryPanel.add(animationPanel);

        JPanel dashboard = new JPanel();
        dashboard.setLayout(null);
        dashboard.setBackground(new Color(20, 20, 35));
        dashboard.setBounds(970, 70, 390, 620);
        add(dashboard);

        JLabel dashTitle = new JLabel("MISSION STATUS PANEL");
        dashTitle.setForeground(Color.WHITE);
        dashTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        dashTitle.setBounds(110, 15, 220, 20);
        dashboard.add(dashTitle);

        riskIndicator = new JPanel();
        riskIndicator.setBounds(145, 50, 90, 90);
        riskIndicator.setBackground(Color.GRAY);
        dashboard.add(riskIndicator);

        riskLabel = new JLabel("--");
        riskLabel.setForeground(Color.WHITE);
        riskLabel.setFont(new Font("Arial", Font.BOLD, 18));
        riskLabel.setBounds(165, 150, 100, 25);
        dashboard.add(riskLabel);

        efficiencyLabel = createDashLabel(dashboard, "Efficiency: -- %", 190, Color.WHITE);
        stabilityLabel = createDashLabel(dashboard, "Stability: -- %", 220, Color.WHITE);
        maxRiskLabel = createDashLabel(dashboard, "Max Risk: -- /100", 250, Color.WHITE);
        altitudeLabel = createDashLabel(dashboard, "Altitude: -- km", 280, Color.WHITE);
        velocityLabel = createDashLabel(dashboard, "Velocity: -- m/s", 310, Color.WHITE);
        deltaVLabel = createDashLabel(dashboard, "Delta-V: -- m/s", 340, Color.WHITE);
        twrLabel = createDashLabel(dashboard, "TWR: --", 370, Color.WHITE);
        pressureLabel = createDashLabel(dashboard, "Pressure: -- Pa", 400, Color.WHITE);
        dragLabel = createDashLabel(dashboard, "Drag: -- N", 430, Color.WHITE);
        gyroLabel = createDashLabel(dashboard, "Gyroscope: --", 460, Color.WHITE);
        accelLabel = createDashLabel(dashboard, "Accelerometer: --", 490, Color.WHITE);
        stateLabel = createDashLabel(dashboard, "Flight State: IDLE", 520, Color.WHITE);

        JLabel riskTitle = new JLabel("RISK HISTORY");
        riskTitle.setForeground(Color.WHITE);
        riskTitle.setBounds(140, 550, 120, 20);
        dashboard.add(riskTitle);

        riskBox = new JTextArea();
        riskBox.setEditable(false);
        riskBox.setBackground(Color.BLACK);
        riskBox.setForeground(Color.YELLOW);
        riskBox.setFont(new Font("Consolas", Font.PLAIN, 11));

        JScrollPane riskScroll = new JScrollPane(riskBox);
        riskScroll.setBounds(85, 575, 220, 35);
        dashboard.add(riskScroll);

        runBtn.addActionListener(e -> runSimulation());
        abortBtn.addActionListener(e -> abortMission());
    }

    private JLabel createDashLabel(JPanel panel, String text, int y, Color color) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setBounds(40, y, 320, 20);
        panel.add(label);
        return label;
    }

    private JSlider createSlider(JPanel panel, String name, int y) {
        JLabel label = new JLabel(name);
        label.setForeground(Color.WHITE);
        label.setBounds(20, y, 250, 20);
        panel.add(label);

        JSlider slider = new JSlider(0, 100);
        slider.setBounds(20, y + 20, 280, 40);
        slider.setBackground(new Color(20, 20, 35));
        slider.setForeground(Color.WHITE);

        panel.add(slider);
        return slider;
    }

    class AnimationPanel extends JPanel {

        Random random = new Random();
        public AnimationPanel() {
            setBackground(Color.BLACK);
            setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(Color.WHITE);

            for (int i = 0; i < 80; i++) {
                int x = random.nextInt(getWidth());
                int y = random.nextInt(getHeight());

                g2.fillOval(x, y, 2, 2);
            }
            g2.setColor(Color.DARK_GRAY);
            g2.fillRect(0, 140, getWidth(), 30);

            g2.setColor(new Color(180, 180, 180));

            for (int i = 0; i < 15; i++) {
                int smokeX = 250 + random.nextInt(50);
                int smokeY = rocketY + 60 + random.nextInt(25);

                g2.fillOval(smokeX, smokeY, 18, 18);
            }

            g2.setColor(Color.ORANGE);
            g2.fillOval(260, rocketY + 60, 18, 35);

            g2.setColor(Color.RED);
            g2.fillOval(264, rocketY + 68, 10, 22);

            g2.setColor(Color.WHITE);
            g2.fillRoundRect(255, rocketY, 28, 65, 10, 10);

            g2.setColor(Color.CYAN);
            g2.fillOval(262, rocketY + 18, 12, 12);

            int[] xPoints = {255, 269, 283};
            int[] yPoints = {rocketY, rocketY - 25, rocketY};

            g2.setColor(Color.RED);
            g2.fillPolygon(xPoints, yPoints, 3);

            g2.setColor(Color.RED);

            g2.fillRect(248, rocketY + 42, 7, 18);
            g2.fillRect(283, rocketY + 42, 7, 18);

            g2.setColor(Color.GREEN);
            g2.setFont(new Font("Consolas", Font.BOLD, 14));
            g2.drawString("LIVE ROCKET LAUNCH VISUALIZATION", 120, 18);
        }
    }

    private void startRocketAnimation() {
        rocketY = 70;
        if (rocketTimer != null && rocketTimer.isRunning()) {
            rocketTimer.stop();
        }
        rocketTimer = new javax.swing.Timer(25, e -> {
            rocketY -= 2;

            animationPanel.repaint();

            if (rocketY < -100) {
                rocketTimer.stop();
                rocketY = 120;
                animationPanel.repaint();
            }
        });
        rocketTimer.start();
    }

    private double kalmanFilter(double measured, double predicted) {
        double gain = 0.8;
        return predicted + gain * (measured - predicted);
    }

    private void updateFlightState(double altitude, double velocity, int fuelValue) {
        if (fuelValue <= 0) {
            flightState = "MISSION COMPLETE";
        }
        else if (altitude < 1000) {
            flightState = "LAUNCH";
        }
        else if (altitude < 5000) {
            flightState = "ASCENT";
        }
        else if (velocity > 5000) {
            flightState = "ORBIT INSERTION";
        }
        else {
            flightState = "CRUISE";
        }
    }

    private int calculateRisk() {
        double normalizedPayload = payload.getValue() / 100.0;
        double normalizedFuel = (100 - fuel.getValue()) / 100.0;
        double normalizedWind = wind.getValue() / 100.0;
        double normalizedEngine = (100 - engine.getValue()) / 100.0;
        double orbitalDeviation = Math.abs(trajectory.getValue() - 70) / 70.0;
        double risk = normalizedPayload * 25 + normalizedFuel * 20 + normalizedWind * 15 + normalizedEngine * 30 + orbitalDeviation * 10;

        if (wind.getValue() > 85) {
            risk += 10;
        }
        if (fuel.getValue() < 20) {
            risk += 12;
        }
        if (engine.getValue() < 30)
            risk += 15;

        return (int) Math.min(risk, 100);
    }

    private double calculateMissionSuccessRate() {
        Random random = new Random();
        int success = 0;

        for (int i = 0; i < 1000; i++) {

            double randomWind = wind.getValue() + random.nextInt(20) - 10;
            double randomFuel = fuel.getValue() + random.nextInt(10) - 5;
            double randomEngine = engine.getValue() + random.nextInt(10) - 5;
            double health = randomFuel * 0.4 + randomEngine * 0.4 - randomWind * 0.2;

            if (health > 40) {
                success++;
            }
        }
        return (success / 1000.0) * 100;
    }

    private void runSimulation() {

        int risk = calculateRisk();

        boolean launchAllowed = true;

        if (risk >= 75 ||
                fuel.getValue() < 25 ||
                wind.getValue() > 80 ||
                engine.getValue() < 35) {

            launchAllowed = false;
        }

        if (launchAllowed) {
            startRocketAnimation();
        }

        riskHistory.add(risk);

        int maxRisk = riskHistory.stream().mapToInt(Integer::intValue).max().orElse(risk);

        int payloadVal = payload.getValue();
        int fuelVal = fuel.getValue();
        int windVal = wind.getValue();
        int engineVal = engine.getValue();
        int orbitVal = trajectory.getValue();

        double efficiency = fuelVal * 0.4 + engineVal * 0.4 + orbitVal * 0.2;
        double stability = 100 - (windVal * 0.5 + Math.abs(orbitVal - 70));
        double initialMass = payloadVal + fuelVal + 500;
        double finalMass = payloadVal + 500;
        double exhaustVelocity = 3500;
        double deltaV = exhaustVelocity * Math.log(initialMass / finalMass);
        double altitude = fuelVal * 120 + engineVal * 8;
        double velocity = (engineVal * 75) - (payloadVal * 1.8);
        double thrust = engineVal * 1500;
        double weight = payloadVal * 9.81;
        double twr = thrust / (weight + 1);
        double rho = 1.225;
        double dynamicPressure = 0.5 * rho * velocity * velocity;
        double dragCoefficient = 0.75;
        double area = 10;
        double dragForce = 0.5 * dragCoefficient * rho * area * velocity * velocity;
        double thermalStress = velocity * 0.12 + dynamicPressure * 0.0005;
        double gyroX = (velocity / 1000.0) + (Math.random() * 0.5);
        double gyroY = (windVal / 50.0) + (Math.random() * 0.5);
        double gyroZ = (orbitVal / 80.0) + (Math.random() * 0.5);
        double accelX = thrust / (weight + 1000);
        double accelY = windVal / 30.0;
        double accelZ = velocity / 1500.0;

        kalmanAltitude = kalmanFilter(altitude, kalmanAltitude);
        kalmanVelocity = kalmanFilter(velocity, kalmanVelocity);
        updateFlightState(kalmanAltitude, kalmanVelocity, fuelVal);

        double engineReliability = engineVal / 100.0;
        double fuelConfidence = fuelVal / 100.0;
        double weatherSafety = 1 - (windVal / 100.0);
        double failureProbability = (1 - (engineReliability * fuelConfidence * weatherSafety)) * 100;
        double missionSuccess = calculateMissionSuccessRate();

        telemetryMap.put("Efficiency", efficiency);
        telemetryMap.put("Stability", stability);
        telemetryMap.put("Altitude", altitude);
        telemetryMap.put("Velocity", velocity);

        missionSuccessQueue.add(missionSuccess);

        alerts.clear();

        if (fuelVal < 25) {
            alerts.add("LOW FUEL RESERVE DETECTED");
        }

        if (windVal > 80) {
            alerts.add("EXTREME ATMOSPHERIC TURBULENCE");
        }

        if (engineVal < 35) {
            alerts.add("ENGINE FAILURE RISK HIGH");
        }

        if (risk > 75) {
            alerts.add("HIGH MISSION FAILURE PROBABILITY");
        }

        logArea.append("\n=================================================\n");
        logArea.append("LIVE TELEMETRY & AEROSPACE ANALYTICS\n");
        logArea.append("=================================================\n\n");
        logArea.append("FLIGHT STATE: " + flightState + "\n\n");
        if (!launchAllowed) {
            logArea.append("LAUNCH STATUS: CANCELLED\n");
            logArea.append("REASON: RISK TOO HIGH - LAUNCH ANIMATION DISABLED\n\n");
        } else {
            logArea.append("LAUNCH STATUS: APPROVED\n");
            logArea.append("ROCKET ANIMATION STARTED SUCCESSFULLY\n\n");
        }
        logArea.append("PAYLOAD MASS: " + payloadVal + " kg\n");
        logArea.append("FUEL LEVEL: " + fuelVal + " %\n");
        logArea.append("WIND PRESSURE: " + windVal + " m/s\n");
        logArea.append("ENGINE HEALTH: " + engineVal + " %\n");
        logArea.append("ORBITAL STABILITY: " + orbitVal + " index\n\n");

        logArea.append("------ CORE ANALYTICS ------\n\n");
        logArea.append("CALCULATED RISK: " + risk + " /100\n");
        logArea.append("MISSION EFFICIENCY: " + efficiency + " %\n");
        logArea.append("SYSTEM STABILITY: " +  stability + " %\n");
        logArea.append("MISSION SUCCESS RATE: " + missionSuccess + " %\n");
        logArea.append("FAILURE PROBABILITY: " +  failureProbability + " %\n\n");

        logArea.append("------ ADVANCED AEROSPACE ANALYTICS ------\n\n");

        logArea.append("ALTITUDE: " +  kalmanAltitude + " km\n");
        logArea.append("VELOCITY: " +  kalmanVelocity + " m/s\n");
        logArea.append("DELTA-V: " +  deltaV + " m/s\n");
        logArea.append("THRUST TO WEIGHT RATIO: " +  twr + "\n");
        logArea.append("DYNAMIC PRESSURE: " +  dynamicPressure + " Pa\n");
        logArea.append("DRAG FORCE: " + dragForce + " N\n");
        logArea.append("THERMAL STRESS: " + thermalStress + " °C\n\n");

        logArea.append("------ SENSOR TELEMETRY ------\n\n");

        logArea.append("GYROSCOPE X: " +  gyroX + " rad/s\n");
        logArea.append("GYROSCOPE Y: " +  gyroY + " rad/s\n");
        logArea.append("GYROSCOPE Z: " +  gyroZ + " rad/s\n\n");
        logArea.append("ACCELEROMETER X: " + accelX + " g\n");
        logArea.append("ACCELEROMETER Y: " + accelY + " g\n");
        logArea.append("ACCELEROMETER Z: " + accelZ + " g\n\n");

        logArea.append("------ LIVE ALERTS ------\n\n");

        if (alerts.isEmpty()) {
            logArea.append("NO CRITICAL ALERTS DETECTED\n");
        }else {
            for (String alert : alerts) {
                logArea.append(alert + "\n");
            }
        }

        logArea.append("\nMAX RECORDED RISK: " + maxRisk + " /100\n");
        riskBox.setText("");

        int missionNo = 1;

        for (int r : riskHistory) {
            riskBox.append("Mission " + missionNo + " -> " + r + "%\n");
            missionNo++;
        }

        efficiencyLabel.setText("Efficiency: " + efficiency + " %");
        stabilityLabel.setText("Stability: " + stability + " %");
        maxRiskLabel.setText("Max Risk: " + maxRisk + " /100");
        altitudeLabel.setText("Altitude: " + kalmanAltitude + " km");
        velocityLabel.setText("Velocity: " + kalmanVelocity + " m/s");
        deltaVLabel.setText("Delta-V: " + deltaV + " m/s");
        twrLabel.setText("TWR: " + twr);
        pressureLabel.setText("Pressure: " + dynamicPressure + " Pa");
        dragLabel.setText("Drag: " + dragForce + " N");
        gyroLabel.setText("Gyroscope: " + gyroX + " rad/s");
        accelLabel.setText("Accelerometer: " + accelX + " g");
        stateLabel.setText("Flight State: " + flightState);

        if (risk < 30) {
            riskIndicator.setBackground(Color.GREEN);
            riskLabel.setText("SAFE");
        }
        else if (risk < 60) {
            riskIndicator.setBackground(Color.YELLOW);
            riskLabel.setText("MOD");
        }
        else if (risk < 80) {
            riskIndicator.setBackground(Color.ORANGE);
            riskLabel.setText("HIGH");
        }
        else {
            riskIndicator.setBackground(Color.RED);
            riskLabel.setText("FAIL");
        }
        fuel.setValue(0);
    }

    private void abortMission() {
        abortLogs.push("Mission Abort Executed");
        flightState = "ABORT";
        logArea.append("\n EMERGENCY ABORT INITIATED \n");
        logArea.append("ALL SYSTEMS TRANSITIONED TO SAFE MODE\n");
        riskIndicator.setBackground(Color.RED);
        riskLabel.setText("ABORT");
        stateLabel.setText("Flight State: ABORT");
    }

    public static void main(String[] args) {
        MissionControlProX app = new MissionControlProX();
        app.setVisible(true);
    }
}