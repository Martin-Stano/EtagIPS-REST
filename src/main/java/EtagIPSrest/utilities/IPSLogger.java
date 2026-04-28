package EtagIPSrest.utilities;

import javafx.scene.control.Alert;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileTime;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public final class IPSLogger {
    static StringBuilder log = new StringBuilder();
    final static String CRLF = "\r\n";
    public String iniPath=getAppPath()+"\\IPSconfig.ini";

    public static void Error(String logError){
        try{
            /*Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(EncodingHelper.ConvertToUTF8("Greška"));
            alert.setHeaderText(EncodingHelper.ConvertToUTF8("Došlo je do greške"));
            alert.setContentText(message);
            alert.showAndWait();*/
            /***************DEBUG****************/
            //System.out.println(message);
            /***************DEBUG****************/
            log(logError);
            LocalDateTime now = LocalDateTime.now();
            String appPath = new File(".").getCanonicalPath();
            long unixNow = new Date().getTime();
            Instant instant = Instant.ofEpochMilli(unixNow);
            DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault());
            String filename = "Error"+DATE_TIME_FORMATTER.format(instant)+".txt";
            Path path = Paths.get(appPath + "\\log\\"+filename);
            String message = now.toString() + " " + logError + CRLF;
            byte[] strToBytes = message.getBytes(StandardCharsets.UTF_8);
            Files.write(path, strToBytes, StandardOpenOption.CREATE, StandardOpenOption.APPEND, StandardOpenOption.WRITE);
        }
        catch (Exception ex){
            System.out.println("IPSLogger.Error exception:"+ex);

        }
    }

    public static void ErrorNotify(String message){
        try{
            /*ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Greška");
            alert.setHeaderText("Došlo je do greške");
            alert.setContentText(message);
            executorService.schedule(()-> Platform.runLater(() -> {
                alert.setResult(ButtonType.OK);
                alert.close();
            }), 3, TimeUnit.SECONDS);*/
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Greška");
            alert.setHeaderText("Došlo je do greške");
            alert.setContentText(message);
            alert.showAndWait();
        }
        catch (Exception ex){
            System.out.println(ex.toString());
        }
       // EtagPfr.utilities.NotificationUtil.showError(message);
    }

    public static void log(String logInfo){
        try {
            LocalDateTime now = LocalDateTime.now();
            //long unixNow = new Date().getTime();
            //Instant instant = Instant.ofEpochMilli(unixNow);

            String appPath = new File(".").getCanonicalPath();
            long unixNow = new Date().getTime();
            Instant instant = Instant.ofEpochMilli(unixNow);
            DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault());
            String filename = "log" + DATE_TIME_FORMATTER.format(instant) + ".txt";
            Path path = Paths.get(appPath + "\\log\\"+filename);
            String message = now.toString() + " " + logInfo + CRLF;
            byte[] strToBytes = message.getBytes(StandardCharsets.UTF_8);
        //    Files.write(path, strToBytes);
            Files.write(path, strToBytes, StandardOpenOption.CREATE, StandardOpenOption.APPEND, StandardOpenOption.WRITE);
        }
        catch (Exception ex){
            System.out.println("IPSLogger.log exception:"+ex);

        }

    }




    public static void Warning(String message){
        try{
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Poruka");
            alert.setHeaderText("");
            alert.setContentText(message);
            alert.showAndWait();
        }
        catch (Exception ex){

        }
    }


    public static void copyDirectory(String sourceDirectoryLocation, String destinationDirectoryLocation)
            throws IOException {
        Files.walk(Paths.get(sourceDirectoryLocation))
                .forEach(source -> {
                    Path destination = Paths.get(destinationDirectoryLocation, source.toString()
                            .substring(sourceDirectoryLocation.length()));
                    try {
                        FileTime creationTime = (FileTime) Files.getAttribute(source, "creationTime");
                        LocalDateTime ldt =  LocalDateTime.ofInstant( creationTime.toInstant(), ZoneId.systemDefault());
                        LocalDateTime now = LocalDateTime.ofInstant( new Date().toInstant(), ZoneId.systemDefault());
                        Duration diff = Duration.between(ldt, now);
                        if(diff.toDays() < 31){
                            Files.copy(source, destination);
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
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
}
