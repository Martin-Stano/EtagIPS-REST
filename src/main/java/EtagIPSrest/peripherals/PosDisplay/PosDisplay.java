package EtagIPSrest.peripherals.PosDisplay;

import com.fazecast.jSerialComm.SerialPort;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class PosDisplay {

    private SerialPort port;
    private BlockingQueue<Runnable> queue = new LinkedBlockingQueue<>();

    public PosDisplay(String portName) {

        port = SerialPort.getCommPort(portName);
        port.setBaudRate(9600);
        port.openPort();

        Thread worker = new Thread(this::processQueue);
        worker.setDaemon(true);
        worker.start();
    }

    private void processQueue() {

        while (true) {

            try {
                Runnable cmd = queue.take();
                cmd.run();
                Thread.sleep(40);
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void send(byte[] data) {
        port.writeBytes(data, data.length);
    }

    private void sendText(String text) {
        send(text.getBytes(StandardCharsets.US_ASCII));
    }

    private void pause(int ms) {
        try { Thread.sleep(ms); } catch (Exception ignored) {}
    }

    public void clear() {

        queue.add(() -> {
            send(new byte[]{0x0C});
            pause(120);
        });
    }

    public void showText(String line1, String line2) {

        line1 = pad(line1, 20);
        line2 = pad(line2, 20);

        String l1 = line1;
        String l2 = line2;

        queue.add(() -> {

            send(new byte[]{0x0C});
            pause(100);

            send(new byte[]{0x1B,0x51,0x41});
            sendText(l1);

            pause(30);

            send(new byte[]{0x1B,0x51,0x42});
            sendText(l2);
        });
    }

    public void showItem(String name, double price) {

        String priceStr = String.format("%.2f", price);

        if (name.length() > 20) {

            scrollText(name, priceStr);
            return;
        }

        String line1 = name;

        int spaces = 20 - priceStr.length();
        String line2 = repeat(" ",spaces) + priceStr;

        showText(line1, line2);
    }

    private void scrollText(String name, String price) {

        queue.add(() -> {

            for (int i = 0; i < name.length() - 19; i++) {

                String part = name.substring(i, i + 20);

                send(new byte[]{0x0C});
                pause(80);

                send(new byte[]{0x1B,0x51,0x41});
                sendText(part);

                send(new byte[]{0x1B,0x51,0x42});
                sendText(pad(price,20));

                pause(300);
            }
        });
    }

    private String pad(String s, int width) {

        if (s.length() >= width)
            return s.substring(0,width);

        return s + repeat(" ",width - s.length());
    }

    public static String repeat(String s, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(s);
        }
        return sb.toString();
    }
}