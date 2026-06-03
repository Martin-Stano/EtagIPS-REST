package EtagIPSrest.IPS_API;

import EtagIPSrest.config.IPSConfig;
import EtagIPSrest.models.BankCommunication.*;
import EtagIPSrest.models.CreditTransferIdentificator;
import EtagIPSrest.utilities.IPSLogger;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import okhttp3.*;
import okio.Buffer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import net.glxn.qrgen.javase.QRCode;

/**
 * Created by marti on 1/28/2025.
 */
public class PaytenAPI {

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final ConcurrentHashMap<String, Call> activeCalls = new ConcurrentHashMap<>();
    private String url;

    public PaytenAPI(){
        setUrl();

    }

    public String getUrl() {
        return url;
    }

    public void setUrl() {
        IPSConfig config= new IPSConfig();
        config.loadConfiguration();
        this.url = config.getUrl();
        System.out.println("URL:"+this.url);
    }

    public static String requestBodyToString(RequestBody requestBody) throws IOException {
        Buffer buffer = new Buffer();
        requestBody.writeTo(buffer);
        return buffer.readUtf8();
    }

    public static BufferedImage generateQRCodeImage(String barcodeText) throws Exception {
        ByteArrayOutputStream stream = QRCode.from(barcodeText).withSize(200,200).stream();


        ByteArrayInputStream bis = new ByteArrayInputStream(stream.toByteArray());
        return ImageIO.read(bis);
    }


    public ResponseCTStatus sendCTStatus(RequestCTStatus requestCTStatus, String token){

        ResponseCTStatus responseCTStatus=null;
        String reqId = "12345";
        try {
            Gson gson = new GsonBuilder().serializeNulls().create();


            RequestBody formBody = RequestBody.create(JSON, gson.toJson(requestCTStatus));

            IPSLogger.log("INFO: sendCTStatus-Request:"+gson.toJson(requestCTStatus));
            Request request = new Request.Builder()
                    .url(this.getUrl()+"/ips/v1/checkCTStatus")
                    .post(formBody)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer "+token)
                    .header("Terminal-Identification", requestCTStatus.getTerminalIdentificator())
                    .tag(reqId) // Opciono: dodaj tag samom requestu
                    .build();
            // OkHttpClient client = new OkHttpClient();
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .build();
            Call call = client.newCall(request);
            activeCalls.put(reqId, call); // Sačuvaj poziv u mapu pre izvršenja

/*            int cnt=0;
            boolean stopWaiting=false;
            while(cnt<3 || stopWaiting) {*/
                Response response = call.execute();

                System.out.println("response code" + response.code());
                IPSLogger.log("INFO: sendCTStatus-response code:"+response.code());
                if (response.code() == 200) {
                    System.out.println("response bodye" + response.body().toString());
                    String jResponse = response.body().string();
                    System.out.println("response bodye" + jResponse);
                    IPSLogger.log("INFO: sendCTStatus-response body:"+jResponse);
                    ObjectMapper objectMapper = new ObjectMapper();
                    responseCTStatus = objectMapper.readValue(jResponse, ResponseCTStatus.class);
                } else {
                    System.out.println("response code:" + response.code());
                    String jResponse = response.body().string();
                    System.out.println("Body:" + jResponse);
                    IPSLogger.log("INFO: sendCTStatus-response body:"+jResponse);
                }
           // }
        }
        catch ( Exception e )
        {

            e.printStackTrace();
        }
        finally {
            activeCalls.remove(reqId);
        }
        return responseCTStatus;

    }

    public ResponseToPay sendRequestToPay(RequestToPay requestToPay, String token){
        ResponseToPay responseToPay=null;
        try {
            Gson gson = new GsonBuilder().serializeNulls().create();


            RequestBody formBody = RequestBody.create(JSON, gson.toJson(requestToPay));
            System.out.println("RequestToPayJSON"+gson.toJson(requestToPay));
            IPSLogger.log("INFO: sendRequestToPay-RequestToPayJSON:"+gson.toJson(requestToPay));
/*            RequestToken requestToken = new RequestToken();
            requestToken.setUserId(user);
            requestToken.setTId(requestToPay.getTerminalIdentificator());
            // String tmpReq="{\"userId\": \"llzblsfrqncybgmojfljrsexxuqmaihkertrwqmenpxewlupxvjraxcjfqolambu\",\"tid\": \"IPS50001\"}";

            ResponseToken responseToken=sendGenerateToken(requestToken);*/
            Request request = new Request.Builder()
                    .url(this.getUrl()+"/ips/v1/requestToPay")
                    .post(formBody)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer "+token)
                    .header("Terminal-Identification", requestToPay.getTerminalIdentificator())
                    .build();
            // OkHttpClient client = new OkHttpClient();
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .build();
            Call call = client.newCall(request);
            Response response = call.execute();
            System.out.println("response code" + response.code());
            IPSLogger.log("INFO: sendRequestToPay-response code:" + response.code());
            if (response.code()==200) {
                System.out.println("response bodye" + response.body().toString());
                String jResponse = response.body().string();
                System.out.println("response bodye" + jResponse);
                IPSLogger.log("INFO: sendRequestToPay-response body:"+jResponse);
                ObjectMapper objectMapper = new ObjectMapper();
                responseToPay = objectMapper.readValue(jResponse, ResponseToPay.class);
            }
            else{
                System.out.println("response code:"+response.code());
                String jResponse = response.body().string();
                System.out.println("Body:"+jResponse);
                IPSLogger.log("INFO: sendRequestToPay-response body:"+jResponse);
            }
        }
        catch ( Exception e )
        {

            e.printStackTrace();
        }
        return responseToPay;

    }

    public ResponsePaymentReturn sendPaymentReturn(RequestPaymentReturn requestPaymentReturn, String token){
        ResponsePaymentReturn responsePaymentReturn=null;
        try {
            Gson gson = new GsonBuilder().serializeNulls().create();


            RequestBody formBody = RequestBody.create(JSON, gson.toJson(requestPaymentReturn));
            System.out.println("requestPaymentReturn json:"+gson.toJson(requestPaymentReturn));
            IPSLogger.log("INFO: sendPaymentReturn-requestPaymentReturn:"+gson.toJson(requestPaymentReturn));
            Request request = new Request.Builder()
                    .url(this.getUrl()+"/ips/v1/paymentReturn")
                    .post(formBody)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer "+token)
                    .header("Terminal-Identification", requestPaymentReturn.getTerminalIdentificator())
                    .build();
            // OkHttpClient client = new OkHttpClient();
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .build();
            Call call = client.newCall(request);
            Response response = call.execute();
            System.out.println("response code" + response.code());
            IPSLogger.log("INFO: sendPaymentReturn-response code:" + response.code());
            if (response.code()==200) {
                System.out.println("response bodye" + response.body().toString());
                String jResponse = response.body().string();
                System.out.println("response bodye" + jResponse);
                IPSLogger.log("INFO: sendPaymentReturn-response body:" + jResponse);
                ObjectMapper objectMapper = new ObjectMapper();
                responsePaymentReturn = objectMapper.readValue(jResponse, ResponsePaymentReturn.class);
            }
            else{
                System.out.println("response code:"+response.code());
                String jResponse = response.body().string();
                System.out.println("Body:"+jResponse);
                IPSLogger.log("INFO: sendPaymentReturn-response body:" + jResponse);
            }
        }
        catch ( Exception e )
        {

            e.printStackTrace();
        }
        return responsePaymentReturn;

    }

    public ResponseToken sendGenerateToken(RequestToken requestToken){
        ResponseToken responseToken=null;
        try {
            Gson gson = new GsonBuilder().serializeNulls().create();


            RequestBody formBody = RequestBody.create(JSON, gson.toJson(requestToken));

            System.out.println(requestBodyToString(formBody));

            Request request = new Request.Builder()
                    .url(this.getUrl()+"/res/v1/generateToken")
                    .post(formBody)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .build();
            OkHttpClient client = new OkHttpClient();

            Call call = client.newCall(request);
            Response response = call.execute();
            System.out.println("response code"+response.code());
            System.out.println("response bodye"+response.body().toString());
            if (response.code()==200) {
                String jResponse = response.body().string();
                System.out.println("response bodye" + jResponse);
                ObjectMapper objectMapper = new ObjectMapper();
                responseToken = objectMapper.readValue(jResponse, ResponseToken.class);
            }
            else{
                System.out.println("response code:"+response.code());
                System.out.println("Body:"+response.body().string());
            }
        }
        catch ( Exception e )
        {

            e.printStackTrace();
        }
        return responseToken;

    }

    public static boolean cancelRequest() {
        String reqId = "12345";
        System.out.println("usao u cancelRequest");
        Call call = activeCalls.get(reqId);
        //boolean requestCanceled =false;
        System.out.println("usaou cancelRequest");
        if (call != null) {
            call.cancel(); // OKHTTP METODA: Momentalno prekida mrežni saobraćaj
            return true;
        }
        return false;
    }

}
