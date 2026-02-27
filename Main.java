import javax.swing.*;
import java.awt.*;
import java.util.LinkedList;
import java.util.Random;

//////////////////// PRODUCTOS ////////////////////

interface Controlador {
    double calcularConsumoBase(int temperatura);
    String getNombre();
}

interface SensorTemperatura {
    int leer(int actual);
}

interface SensorHumedad {
    int leer(int actual);
}

//////////////////// ABSTRACT FACTORY ////////////////////

interface FabricaSistema {
    Controlador crearControlador();
    SensorTemperatura crearSensorTemp();
    SensorHumedad crearSensorHum();
}

//////////////////// FAMILIA ESP32 ////////////////////

class ControlESP32 implements Controlador {
    public double calcularConsumoBase(int temperatura) {
        return 3.0;
    }
    public String getNombre() { return "ESP32 3.3V IoT"; }
}

class SensorTempESP32 implements SensorTemperatura {
    public int leer(int actual) {
        return actual + new Random().nextInt(3) - 1;
    }
}

class SensorHumESP32 implements SensorHumedad {
    public int leer(int actual) {
        return actual + new Random().nextInt(5) - 2;
    }
}

class ESP32Factory implements FabricaSistema {
    public Controlador crearControlador() { return new ControlESP32(); }
    public SensorTemperatura crearSensorTemp() { return new SensorTempESP32(); }
    public SensorHumedad crearSensorHum() { return new SensorHumESP32(); }
}

//////////////////// FAMILIA ARDUINO ////////////////////

class ControlArduino implements Controlador {
    public double calcularConsumoBase(int temperatura) {
        return 5.0;
    }
    public String getNombre() { return "Arduino 5V Industrial"; }
}

class SensorTempArduino implements SensorTemperatura {
    public int leer(int actual) {
        return actual + new Random().nextInt(4) - 2;
    }
}

class SensorHumArduino implements SensorHumedad {
    public int leer(int actual) {
        return actual + new Random().nextInt(6) - 3;
    }
}

class ArduinoFactory implements FabricaSistema {
    public Controlador crearControlador() { return new ControlArduino(); }
    public SensorTemperatura crearSensorTemp() { return new SensorTempArduino(); }
    public SensorHumedad crearSensorHum() { return new SensorHumArduino(); }
}

//////////////////// GUI ////////////////////

public class Main extends JFrame {

    private JComboBox<String> combo;
    private JLabel lblTempValor;
    private JLabel lblHumValor;
    private JTextArea areaHistorial;
    private JTextArea areaAlertas;

    private int temperatura = 25;
    private int humedad = 50;

    private LinkedList<String> historial = new LinkedList<>();

    private FabricaSistema fabrica;
    private Controlador controlador;
    private SensorTemperatura sensorTemp;
    private SensorHumedad sensorHum;

    public Main() {

        setTitle("GALPÓN INTELIGENTE");
        setSize(900,520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        Color fondo = new Color(25,25,25);

        JPanel panelIzq = new JPanel();
        panelIzq.setLayout(new BoxLayout(panelIzq, BoxLayout.Y_AXIS));
        panelIzq.setBackground(fondo);
        panelIzq.setPreferredSize(new Dimension(300,520));

        combo = new JComboBox<>(new String[]{"ESP32","Arduino"});
        combo.setMaximumSize(new Dimension(250,30));

        lblTempValor = new JLabel("25 °C");
        lblTempValor.setFont(new Font("Arial", Font.BOLD, 40));
        lblTempValor.setForeground(Color.GREEN);

        lblHumValor = new JLabel("50 %");
        lblHumValor.setFont(new Font("Arial", Font.BOLD, 40));
        lblHumValor.setForeground(Color.CYAN);

        JLabel lblTempTitulo = new JLabel("TEMPERATURA");
        lblTempTitulo.setForeground(Color.WHITE);

        JLabel lblHumTitulo = new JLabel("HUMEDAD");
        lblHumTitulo.setForeground(Color.WHITE);

        panelIzq.add(Box.createVerticalStrut(20));
        panelIzq.add(combo);
        panelIzq.add(Box.createVerticalStrut(40));
        panelIzq.add(lblTempTitulo);
        panelIzq.add(lblTempValor);
        panelIzq.add(Box.createVerticalStrut(40));
        panelIzq.add(lblHumTitulo);
        panelIzq.add(lblHumValor);

        add(panelIzq, BorderLayout.WEST);

        areaHistorial = new JTextArea();
        areaHistorial.setBackground(Color.BLACK);
        areaHistorial.setForeground(Color.WHITE);
        areaHistorial.setEditable(false);

        areaAlertas = new JTextArea();
        areaAlertas.setBackground(new Color(60,0,0));
        areaAlertas.setForeground(Color.RED);
        areaAlertas.setEditable(false);
        areaAlertas.setPreferredSize(new Dimension(400,140));

        JPanel panelDer = new JPanel(new BorderLayout());
        panelDer.setBackground(fondo);
        panelDer.add(new JScrollPane(areaHistorial), BorderLayout.CENTER);
        panelDer.add(areaAlertas, BorderLayout.SOUTH);

        add(panelDer, BorderLayout.CENTER);

        inicializarFabrica();

        javax.swing.Timer timer = new javax.swing.Timer(3000, e -> actualizar());
        timer.start();

        combo.addActionListener(e -> inicializarFabrica());
    }

    private void inicializarFabrica() {

        String tipo = combo.getSelectedItem().toString();

        if (tipo.equals("ESP32")) fabrica = new ESP32Factory();
        if (tipo.equals("Arduino")) fabrica = new ArduinoFactory();

        controlador = fabrica.crearControlador();
        sensorTemp = fabrica.crearSensorTemp();
        sensorHum = fabrica.crearSensorHum();
    }

    private void actualizar() {

        temperatura = sensorTemp.leer(temperatura);
        humedad = sensorHum.leer(humedad);

        lblTempValor.setText(temperatura + " °C");
        lblHumValor.setText(humedad + " %");

        boolean ventilador = false;
        boolean calefaccion = false;
        boolean deshumidificador = false;

        double consumoBase = controlador.calcularConsumoBase(temperatura);
        double consumoExtra = 0;

        if (temperatura > 32) {
            ventilador = true;
            consumoExtra += 2.0;
            lblTempValor.setForeground(Color.RED);
        } 
        else if (temperatura < 18) {
            calefaccion = true;
            consumoExtra += 3.0;
            lblTempValor.setForeground(Color.CYAN);
        } 
        else {
            lblTempValor.setForeground(Color.GREEN);
        }

        if (humedad > 75) {
            deshumidificador = true;
            consumoExtra += 1.5;
        }

        double consumoTotal = consumoBase + consumoExtra;
        double energiaDiaria = consumoTotal * 12 / 1000;

        String registro = controlador.getNombre() +
                " | T=" + temperatura +
                "°C | H=" + humedad +
                "% | W=" + consumoTotal +
                " | kWh=" + energiaDiaria;

        historial.addFirst(registro);
        if(historial.size() > 15)
            historial.removeLast();

        areaHistorial.setText("");
        for(String s : historial)
            areaHistorial.append(s + "\n");

        areaAlertas.setText("");

        if (ventilador)
            areaAlertas.append("VENTILADOR ACTIVADO\n→ Reducción térmica en proceso\n\n");

        if (calefaccion)
            areaAlertas.append("CALEFACCIÓN ACTIVADA\n→ Incrementando temperatura\n\n");

        if (deshumidificador)
            areaAlertas.append("DESHUMIDIFICADOR ACTIVADO\n→ Controlando humedad\n\n");

        if (!ventilador && !calefaccion && !deshumidificador)
            areaAlertas.append("Sistema estable\nNo se requieren actuadores\n");
    }

    public static void main(String[] args) {
        new Main().setVisible(true);
    }
}