package EtagIPSrest;

import java.awt.*;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.net.URL;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import EtagIPSrest.helpers.WarmupDialog;
import EtagIPSrest.utilities.IPSLogger;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.*;
import javafx.stage.Stage;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.ErrorPage;
import org.glassfish.jersey.servlet.ServletContainer;

import EtagIPSrest.config.RestConfig;


public class EtagIPSrest extends Application {

/*	public static void main(String[] args) throws LifecycleException, ServletException {
            Tomcat tomcat = new Tomcat();
            tomcat.setPort(8008);
        String tmp =new File(".").getAbsolutePath();
        System.out.println(tmp);
            //Context context = tomcat.addWebapp("/api", new File(".").getAbsolutePath());
        Context context = tomcat.addWebapp("/api", tmp);
        System.out.println(context.getEncodedPath());
            ServletContainer servletContainer = new ServletContainer(new RestConfig());
            tomcat.addServlet("/api", "restConfig", servletContainer);
            context.addServletMappingDecoded("/v1*//*", "restConfig");
        System.out.println(tomcat.toString());
            tomcat.start();
            tomcat.getServer().await();
	}*/
    @Override
    public void start(Stage primaryStage) throws Exception {
        Platform.setImplicitExit(false);

        IPSLogger.log("INFO: **** Application start! ***");
        new Thread(() -> {
            try {

                Tomcat tomcat = new Tomcat();
                tomcat.setPort(8008);
                String tmp =new File(".").getAbsolutePath();
                System.out.println(tmp);
                //Context context = tomcat.addWebapp("/api", new File(".").getAbsolutePath());
                Context context = tomcat.addWebapp("/api", tmp);
                System.out.println(context.getEncodedPath());
                ServletContainer servletContainer = new ServletContainer(new RestConfig());
                tomcat.addServlet("/api", "restConfig", servletContainer);
                context.addServletMappingDecoded("/v1/*", "restConfig");


                // Kreirajte jednostavan servlet koji samo vraća JSON
                Tomcat.addServlet(context, "defaultError", new HttpServlet() {
                    @Override
                    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
                        resp.setContentType("application/json");
                        resp.setStatus(404);
                        resp.setStatus(405);
                        resp.getWriter().write("{\"statusCode\": \"9999\", \"statusDescription\": \"ERROR\"}");
                    }
                });
                context.addServletMappingDecoded("/fallback-error", "defaultError");


                ErrorPage ep = new ErrorPage();
                ep.setErrorCode(404);
                ep.setLocation("/fallback-error");
                context.addErrorPage(ep);


                ErrorPage error405Page = new ErrorPage();
                error405Page.setErrorCode(405);
                error405Page.setLocation("/fallback-error"); // Može da ide na isti servlet kao i 404
                context.addErrorPage(error405Page);


                ErrorPage error500Page = new ErrorPage();
                error500Page.setErrorCode(500);
                error500Page.setLocation("/fallback-error");
                context.addErrorPage(error500Page);

                System.out.println(tomcat.toString());
                tomcat.start();
                tomcat.getServer().await();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        primaryStage.setTitle("Embedded Tomcat with JavaFX");
        primaryStage.setScene(new Scene(new javafx.scene.control.Label("Server Running...")));
        setupSystemTray();

        WarmupDialog.showWarmupDialog();
       // primaryStage.show();
    }


    private void setupSystemTray() {
        //Check the SystemTray support
        System.out.println("SystemTray");
        if (!SystemTray.isSupported()) {
          //  IPSLogger.log("WARNING:SystemTray is not supported");
            return;
        }
        final PopupMenu popup = new PopupMenu();
        URL url = getClass().getResource("/IPSlogo105x80transparent.png");
     //   Image image =new Image("EtagPfr/riviaELPFR48.png")
        System.out.println("path:"+url);
        Image image = Toolkit.getDefaultToolkit().getImage(url);
        final TrayIcon trayIcon = new TrayIcon(image);
        final SystemTray tray = SystemTray.getSystemTray();
        MenuItem exitItem = new MenuItem("Zatvori");
        popup.add(exitItem);
        trayIcon.setImageAutoSize(true);
        trayIcon.setPopupMenu(popup);

 /*       trayIcon.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    Platform.runLater(() -> parentWindow.show());
                }
            }
        });*/

        try {
            tray.add(trayIcon);
        } catch (AWTException e) {
         //   IPSLogger.log("ERROR:setupSystemTray failed "+e);
         //   IPSLogger.Error("Error: PfrControlller.setupSystemTray() TrayIcon could not be added.! "+e);
            return;
        }

        exitItem.addActionListener(e -> {

        //    IPSLogger.log("INFO: **** Application exit! ***");
            Platform.exit();
            System.exit(0);
        });
    }

}
