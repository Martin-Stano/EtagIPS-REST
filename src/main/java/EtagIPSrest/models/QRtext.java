package EtagIPSrest.models;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/**
 * Created by marti on 1/28/2025.
 */
public class QRtext {
    String qrText;

    public QRtext(Double amount, String creditTransferIdentificator){
        DecimalFormatSymbols decimalFormatSymbols = new DecimalFormatSymbols();
        decimalFormatSymbols.setDecimalSeparator(',');
        // decimalFormatSymbols.setGroupingSeparator('.');

        DecimalFormat decimalFormat = new DecimalFormat("#,##0.00", decimalFormatSymbols);
        decimalFormat.setGroupingUsed(false);
        this.qrText="K:PT|V:01|C:1|R:265201031000620761|N:RADUN AVIA|I:RSD"+decimalFormat.format(amount)+"|SF:289|S:IPS Prodaja - test|M:5311|RP:"+creditTransferIdentificator;
    }
    public String getQrText(){
        return qrText;
    }
}
