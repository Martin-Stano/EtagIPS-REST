package EtagIPSrest.config;

import java.io.File;
import java.io.IOException;
import org.ini4j.Wini;

/**
 * Created by marti on 3/17/2025.
 */
public class IPSConfig {
    public String iniPath=getAppPath()+"\\IPSconfig.ini";

    String companyName;
    String storeName;
    String currencyID;
    String currencyName;
    String userID;
    String terminalIdentificator;
    String account;
    String mcc;
    String displayPort;
    String url;



    public void loadConfiguration() {

        try {
            Wini ini = new Wini();
            File fIni = new File(iniPath);
            ini.load(fIni);

            setCompanyName(ini.get("General").fetch("companyName", "NO"));
            setStoreName(ini.get("General").fetch("storeName", "NO"));
            setCurrencyID(ini.get("General").fetch("currencyID", "NO"));
            setCurrencyName(ini.get("General").fetch("currencyName", "NO"));

            setUserID(ini.get("General").fetch("userID", "NO"));
            setTerminalIdentificator(ini.get("General").fetch("terminalIdentificator", "NO"));
            setAccount(ini.get("General").fetch("account", "NO"));
            setMcc(ini.get("General").fetch("MCC", "NO"));
            setUrl((ini.get("General").fetch("url", "https://tipspksecomm.raiffeisenbank.rs")));

            setDisplayPort((ini.get("Display").fetch("port", "0")));



        } catch (Exception e) {
            System.out.println("Error: IPSConfig.loadConfiguration from ini():" + e);


        }

    }
    private String getAppPath(){

        String result="";
        try {
            result = new File(".").getCanonicalPath();

        }
        catch (Exception ex) {

        }
        return result;
    }


    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getStoreName() {
        return storeName;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public String getCurrencyID() {
        return currencyID;
    }

    public void setCurrencyID(String currencyID) {
        this.currencyID = currencyID;
    }

    public String getCurrencyName() {
        return currencyName;
    }

    public void setCurrencyName(String currencyName) {
        this.currencyName = currencyName;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getTerminalIdentificator() {
        return terminalIdentificator;
    }

    public void setTerminalIdentificator(String terminalIdentificator) {
        this.terminalIdentificator = terminalIdentificator;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getMcc() {
        return mcc;
    }

    public void setMcc(String mcc) {
        this.mcc = mcc;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDisplayPort() {
        return displayPort;
    }

    public void setDisplayPort(String displayPort) {
        this.displayPort = displayPort;
    }
}
