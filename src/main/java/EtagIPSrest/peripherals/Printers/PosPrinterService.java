package EtagIPSrest.peripherals.Printers;

/**
 * Created by marti on 4/17/2026.
 */
import javax.print.*;
import javax.print.attribute.HashPrintRequestAttributeSet;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;

import java.awt.*;
import java.awt.print.*;
import javax.print.attribute.PrintRequestAttributeSet;

public class PosPrinterService {

    private final String printerName;

    /**
     * @param printerName Tačan naziv štampača iz Windows "Printers & Scanners"
     */
    public PosPrinterService(String printerName) {
        this.printerName = printerName;
    }

    /**
     * Glavna metoda za slanje teksta na štampač
     * @param text Tekst koji treba odštampati
     */
 /*   public void printText(String text) {
        try {
            // Pronalaženje printera
            PrintService service = findPrintService(this.printerName);
            if (service == null) {
                System.out.println("Štampač nije pronađen: " + this.printerName);
                return;
            }

            // Dodajemo par praznih linija na kraju da tekst izađe izvan glave štampača
            String finalContent = text + "\n\n\n\n";

            // Koristimo CP852 za naša slova (ŠĐČĆŽ) - većina POS printera u Srbiji to koristi
            byte[] bytes = finalContent.getBytes("UTF-8");

            executePrint(service, bytes);

            // Opciono: Pošalji komandu za sečenje papira (ESC/POS komanda)
           // cutPaper(service);

        } catch (Exception e) {
            System.out.println("Greška u radu sa štampačem: " + e.getMessage());
        }
    }*/

    public void printText(String text) {
        try {
            PrintService service = findPrintService(this.printerName);
            if (service == null) {
                System.err.println("Štampač '" + this.printerName + "' nije pronađen.");
                return;
            }

            // POS štampači vole \r\n za novi red
            String content = text.replaceAll("\n", "\r\n") + "\r\n\r\n\r\n\r\n";

            // CP852 je standard za EX-YU prostore na termalnim štampačima
            byte[] bytes = content.getBytes(Charset.forName("CP852"));

            DocPrintJob job = service.createPrintJob();
            DocFlavor flavor = DocFlavor.BYTE_ARRAY.AUTOSENSE;
            Doc doc = new SimpleDoc(bytes, flavor, null);

            System.out.println("Šaljem podatke na štampač...");
            job.print(doc, new HashPrintRequestAttributeSet());
            System.out.println("Podaci poslati!");

        } catch (Exception e) {
            System.err.println("Greška: " + e.getMessage());
        }
    }


    public void printAsDocument(String text) {
        System.out.println("stampanje"+text);
        try {
            PrintService service = findPrintService(this.printerName);
            if (service == null) {
                System.err.println("Štampač nije pronađen.");
                return;
            }

            PrinterJob job = PrinterJob.getPrinterJob();
            job.setPrintService(service);

            // 1. DEFINISANJE VELIČINE PAPIRA (80mm širina)
            PageFormat pf = job.defaultPage();
            Paper paper = pf.getPaper();

            // Širina 80mm je otprilike 226 poena (1 inch = 72 poena)
            double width = 226;
            // Visinu stavljamo veliku da drajver ne prekine štampu (rolna)
            double height = 3000;

            paper.setSize(width, height);
            paper.setImageableArea(0, 0, width, height);
            pf.setPaper(paper);
            pf.setOrientation(PageFormat.PORTRAIT);

            job.setPrintable(new Printable() {
                @Override
                public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) {
                    if (pageIndex > 0) return NO_SUCH_PAGE;

                    Graphics2D g2d = (Graphics2D) graphics;
                    g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
                    g2d.setFont(new Font("Monospaced", Font.PLAIN, 9));
                    g2d.setColor(Color.BLACK);

                    int y = 10;
                    for (String line : text.split("\n")) {
                        g2d.drawString(line, 0, y);
                        y += g2d.getFontMetrics().getHeight();
                    }

                    return PAGE_EXISTS;
                }
            }, pf); // Prosleđujemo pf (PageFormat) ovde!

            job.print();
            System.out.println("Podaci poslati!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    /**
     * Komanda za automatsko sečenje papira (ESC/POS standard)
     */
    private void cutPaper(PrintService service) {
        try {
            // Standardni ESC/POS kodovi za sečenje: GS V 66 0
            byte[] cutCommand = new byte[]{0x1D, 0x56, 0x42, 0x00};
            executePrint(service, cutCommand);
        } catch (Exception e) {
            System.out.println("Štampač ne podržava komandu za sečenje.");
        }
    }

    private void executePrint(PrintService service, byte[] data) throws PrintException {
        InputStream is = new ByteArrayInputStream(data);
        DocFlavor flavor = DocFlavor.INPUT_STREAM.AUTOSENSE;
        Doc doc = new SimpleDoc(is, flavor, null);
        DocPrintJob job = service.createPrintJob();
        job.print(doc, new HashPrintRequestAttributeSet());
    }

    private PrintService findPrintService(String name) {
        PrintService[] services = PrintServiceLookup.lookupPrintServices(null, null);
        for (PrintService service : services) {
            if (service.getName().equalsIgnoreCase(name)) {
                return service;
            }
        }
        return null;
    }
}

