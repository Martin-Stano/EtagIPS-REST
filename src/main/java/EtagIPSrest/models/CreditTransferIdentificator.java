package EtagIPSrest.models;

import EtagIPSrest.config.IPSConfig;
import com.google.gson.Gson;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.Year;

/**
 * Created by marti on 1/28/2025.
 */
public class CreditTransferIdentificator {
    private int cnt=0;
    private IPSConfig config = new IPSConfig();

    private final static CreditTransferIdentificator INSTANCE = new CreditTransferIdentificator();
    private CreditTransferIdentificator(){
        config.loadConfiguration();
    }

    public static CreditTransferIdentificator getInstace() {
        return INSTANCE;
    }
    public String getCreditTransferIdentificator()
    {

        System.out.println("*** getCreditTransferIdentificator ***");
        String identificator="";
        int dayOfYear = LocalDate.now().getDayOfYear();
        CTI cti=readCTI();
        if(cti.getYear()!=Year.now().getValue() || cti.getDay()!=dayOfYear)
        {
            cti.setTransactionNumber(1);
            cti.setDay(dayOfYear);
            cti.setYear(Year.now().getValue());
        }
        else
        {
            cti.setTransactionNumber(cti.getTransactionNumber()+1);
        }
        if(!saveCTI(cti)){
            System.out.println("Greska-cti nije snimljen");
        }
        identificator=config.getTerminalIdentificator()+String.format("%ty", Year.now())+String.format("%03d", dayOfYear)+String.format("%06d", cti.getTransactionNumber());
        System.out.println("CTI:"+identificator);
        return identificator;
    }

    public CTI readCTI(){
        CTI cti = new CTI();
        try {
            String appPath = new File(".").getCanonicalPath();
            Gson gson = new Gson();
            String cTIPath = appPath +  "\\CTI.json";
            String cTIJson = readFile(cTIPath, Charset.forName("utf-8"));

            if (!cTIJson.isEmpty()) {
                cti = gson.fromJson(cTIJson, CTI.class);

            }


        } catch (Exception e) {
            System.out.println("ERROR:PfrConfiguration.getInitialized:Exception="+e);

        }
        return cti;
    }


    public boolean saveCTI(CTI cti){
        boolean saved=false;

        try {
            String appPath = new File(".").getCanonicalPath();
            Gson gson = new Gson();
            String cTIPath = appPath +  "\\CTI.json";
            String cTIJson = gson.toJson(cti);
            byte[] cTIBytes = cTIJson.getBytes(StandardCharsets.UTF_8);
            Files.write(Paths.get(cTIPath), cTIBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
            saved=true;
        } catch (Exception e) {
            System.out.println("ERROR:PfrConfiguration.getInitialized:Exception="+e);

        }
        return saved;
    }

    public IPSConfig getConfig() {
        return config;
    }

    public void setConfig(IPSConfig config) {
        this.config = config;
    }

    static String readFile(String path, Charset encoding)
            throws IOException {
        String result = "";
        if (Files.exists(Paths.get(path))) {
            byte[] encoded = Files.readAllBytes(Paths.get(path));
            result = new String(encoded, encoding);
        }

        return result;

    }
}
