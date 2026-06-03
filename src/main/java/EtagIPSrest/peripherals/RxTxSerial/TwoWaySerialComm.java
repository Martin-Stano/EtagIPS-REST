package EtagIPSrest.peripherals.RxTxSerial;

import gnu.io.*;

import java.io.*;

public class TwoWaySerialComm implements SerialPortEventListener
{

    private BufferedReader input;
    public TwoWaySerialComm()
    {
        super();
    }

    public void connect ( String portName, String message ) throws Exception
    {

            CommPortIdentifier portIdentifier = CommPortIdentifier.getPortIdentifier(portName);
            if (portIdentifier.isCurrentlyOwned()) {
                System.out.println("Error: Port is currently in use");

            } else {
                CommPort commPort = portIdentifier.open(this.getClass().getName(), 2000);

                if (commPort instanceof SerialPort) {
                    SerialPort serialPort = (SerialPort) commPort;
                    try {
                    serialPort.setSerialPortParams(9600, SerialPort.DATABITS_8, SerialPort.STOPBITS_1, SerialPort.PARITY_NONE);

                    InputStream in = serialPort.getInputStream();
                    input = new BufferedReader(new InputStreamReader(serialPort.getInputStream()));
                    OutputStream out = serialPort.getOutputStream();
                    serialPort.addEventListener(this);
                    serialPort.notifyOnDataAvailable(true);
                    // (new Thread(new SerialReader(in))).start();
                    // (new Thread(new SerialWriter(out))).start();
                    SerialSender sender = new SerialSender(out);
                    sender.send(message);
                    Thread.sleep(100);
                    serialPort.close();
                    }
                    catch (Exception ex){

                    }
                    finally{
                        serialPort.close();
                    }

                } else {
                    System.out.println("Error: Only serial ports are handled by this example.");
                }

            }

    }

    public synchronized void serialEvent(SerialPortEvent oEvent) {
        System.out.println("kom event");
        if (oEvent.getEventType() == SerialPortEvent.DATA_AVAILABLE) {
            System.out.println("kom event DATA_AVAILABLE");
            try {
                String inputLine=null;
                char[] buffer = new char[1024];
                if (input.ready()) {
                    System.out.println("kom event ready");
                    int a = input.read(buffer);
                    inputLine= new String(buffer);
                    System.out.println("stiglo na kom port:"+inputLine);
                }

            } catch (Exception e) {
                System.err.println(e.toString());
            }
        }
        // Ignore all the other eventTypes, but you should consider the other ones.
    }
    /** */
    public static class SerialReader implements Runnable
    {
        InputStream in;

        public SerialReader ( InputStream in )
        {
            this.in = in;
        }

        public void run ()
        {
            byte[] buffer = new byte[1024];
            int len = -1;
            try
            {
                while ( ( len = this.in.read(buffer)) > -1 )
                {
                    System.out.print(new String(buffer,0,len));
                }
            }
            catch ( IOException e )
            {
                e.printStackTrace();
            }
        }
    }

    /** */
/*    public static class SerialWriter implements Runnable
    {
        OutputStream out;

        public SerialWriter ( OutputStream out )
        {
            this.out = out;
        }

        public void run ()
        {
            try
            {
                String c = "Kukuriku";
   //             while ( ( c = System.in.read()) > -1 )
    //            {
                    this.out.write(c.getBytes());
  //              }
            }
            catch ( IOException e )
            {
                e.printStackTrace();
            }
        }
    }*/

    public static class SerialSender
    {
        OutputStream out;

        public SerialSender ( OutputStream out )
        {
            this.out = out;
        }

        public void send (String output)
        {
            try
            {
               // String c = "Kukuriku";
                //             while ( ( c = System.in.read()) > -1 )
                //            {
                this.out.write(output.getBytes());
                //              }
            }
            catch ( IOException e )
            {
                e.printStackTrace();
            }
        }
    }

/*    public static void main ( String[] args )
    {
    try
    {
        (new TwoWaySerialComm()).connect("COM3");
    }
    catch ( Exception e )
    {
        // TODO Auto-generated catch block
        e.printStackTrace();
    }
}*/
}
