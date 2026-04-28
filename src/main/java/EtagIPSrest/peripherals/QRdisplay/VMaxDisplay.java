package EtagIPSrest.peripherals.QRdisplay;

import EtagIPSrest.peripherals.RxTxSerial.TwoWaySerialComm;

/**
 * Created by marti on 1/28/2025.
 */
public class VMaxDisplay {
    String port;
    TwoWaySerialComm display = new TwoWaySerialComm();
/*    public void VMaxDisplay(String port){
        this.port=port;
    }*/
/*    public void VMaxDisplay(){

    }*/
    public boolean sendQRtext(String qrText, Double amount)
    {
        boolean sent =false;
        try
        {
            byte[] messageCode={0x02,0x07,0x1D,0x02,0x00};
            String messageCodeS=new String(messageCode);
            byte[] messageCodeEnd={0x00};
            String messageCodeSEnd=new String(messageCodeEnd);
            //(display new TwoWaySerialComm()).connect("COM4");
           // display.connect(port,"IZNOS ZA NAPLATU:"+String.valueOf(amount));
            Thread.sleep(200);
            display.connect(port,messageCodeS+qrText+messageCodeSEnd);
           //display.connect(port,messageCodeS+qrText);
            sent=true;
        }
        catch ( Exception e )
        {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return sent;
    }
    public boolean sendText(String text)
    {
        boolean sent =false;
        try
        {
            byte[] messageCode={0x0C};
            String messageCodeS=new String(messageCode);
            //(display new TwoWaySerialComm()).connect("COM4");
            Thread.sleep(250);
            display.connect(port,messageCodeS); //brisanje displeja
            System.out.println(formatForPosDisplay(text));
            System.out.println(String.join("",formatForPosDisplay(text)));
            Thread.sleep(1000);
            display.connect(port,String.join("",formatForPosDisplay(text)));

            sent=true;
        }
        catch ( Exception e )
        {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return sent;
    }

    public boolean clearDisplay()
    {
        boolean cleared =false;
        try
        {
            byte[] messageCode={0x0C};
            String messageCodeS=new String(messageCode);
            //(display new TwoWaySerialComm()).connect("COM4");
            Thread.sleep(250);
            display.connect(port,messageCodeS); //brisanje displeja
            cleared=true;
        }
        catch ( Exception e )
        {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return cleared;
    }

    private static String[] formatForPosDisplay(String text) {

        if (text == null) text = "";
        text = text.trim();

        String line1 = "";
        String line2 = "";

        String[] words = text.split("\\s+");

        for (String word : words) {

            if (line1.isEmpty())
                line1 = word.length() > 20 ? word.substring(0,20) : word;

            else if (line1.length() + 1 + word.length() <= 20)
                line1 += " " + word;

            else if (line2.isEmpty())
                line2 = word.length() > 20 ? word.substring(0,20) : word;

            else if (line2.length() + 1 + word.length() <= 20)
                line2 += " " + word;

            else {
                if (line2.length() > 17)
                    line2 = line2.substring(0,17) + "...";
                else
                    line2 += "...";
                break;
            }
        }

        return new String[]{
                center(line1,20),
                center(line2,20)
        };
    }

    private static String center(String text, int width) {

        int padding = width - text.length();
        int left = padding / 2;
        int right = padding - left;

        return repeat(" ", left) + text + repeat(" ", right);
    }

    public static String repeat(String s, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(s);
        }
        return sb.toString();
    }

    public String getPort() {
        return port;
    }

    public void setPort(String port) {
        this.port = port;
    }
}
