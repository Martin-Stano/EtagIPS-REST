package EtagIPSrest.resources;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;

import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

import EtagIPSrest.IPS_API.PaytenAPI;
import EtagIPSrest.config.IPSConfig;
import EtagIPSrest.models.BankCommunication.*;
import EtagIPSrest.models.CreditTransferIdentificator;
import EtagIPSrest.models.Example;
import EtagIPSrest.models.QRtext;
import EtagIPSrest.models.Transaction;
import EtagIPSrest.peripherals.Printers.PosPrinterService;
import EtagIPSrest.peripherals.QRdisplay.VMaxDisplay;
import EtagIPSrest.utilities.IPSLogger;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Path("/ips")
public class IpsResource {
	private static List<Example> examples = new ArrayList<>();
	private RequestToken requestToken;
	private PaytenAPI paytenAPI = new PaytenAPI();
	private Semaphore tasksSemaphore = new Semaphore(1, false);
	//private boolean canceled=false;
	public static final AtomicBoolean canceled = new AtomicBoolean(false);
	RequestToPay requestToPay = new RequestToPay();
	private boolean isDialogOpen = false;

	private static final ConcurrentHashMap<String, Thread> runningThreads = new ConcurrentHashMap<>();


	static {
		examples.add(new Example(1, "Example 1aabcd"));
		examples.add(new Example(2, "Example 2babcd"));
		examples.add(new Example(3, "Example 3cabcd"));
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public List<Example> getAllExamples() {
		return examples;
	}

	@GET
	@Path("/{id}")
	@Produces(MediaType.APPLICATION_JSON)
	public Example getExampleById(@PathParam("id") int id) {
		return examples.get(id - 1);
	}

	@PUT
	@Path("/{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Example putExampleById(@PathParam("id") int id, Example updatedExample) {
		return examples.set(id - 1, updatedExample);
	}

	@POST
	@Path("/post")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Example newExample(Example newExample) {
		examples.add(newExample);
		return newExample;
	}

	@POST
	@Path("/scanQR")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public ResponseCTStatus scanQR(Transaction transaction) {
		ResponseCTStatus responseStatus = null;
		ResponseToken token = null;
		canceled.set(false);
		CreditTransferIdentificator creditTransferIdentificator = null;
		creditTransferIdentificator = CreditTransferIdentificator.getInstace();
		String s_creditTransferIdentificator = creditTransferIdentificator.getCreditTransferIdentificator();
		runningThreads.put("12345", Thread.currentThread());
		System.out.println(transaction.getAmount());
		QRtext qrText = new QRtext(transaction.getAmount(), s_creditTransferIdentificator);
		VMaxDisplay display = new VMaxDisplay();
		//PosDisplay display = new PosDisplay("COM3");
		display.setPort(creditTransferIdentificator.getConfig().getDisplayPort());

		requestToken = new RequestToken();
		requestToken.setUserId(creditTransferIdentificator.getConfig().getUserID());
		requestToken.setTId(creditTransferIdentificator.getConfig().getTerminalIdentificator());
		token = paytenAPI.sendGenerateToken(requestToken);
		if (token != null) {
			DecimalFormatSymbols decimalFormatSymbols = new DecimalFormatSymbols();
			decimalFormatSymbols.setDecimalSeparator(',');
			//CreditTransferIdentificator creditTransferIdentificator=null;
			DecimalFormat decimalFormat = new DecimalFormat("#,##0.00", decimalFormatSymbols);
			decimalFormat.setGroupingUsed(false);

			RequestCTStatus requestCTStatus = new RequestCTStatus();
			//creditTransferIdentificator=CreditTransferIdentificator.getInstace();
			//requestCTStatus.setCreditTransferIdentificator("IPS5000125028000001");
			//	requestCTStatus.setCreditTransferIdentificator(creditTransferIdentificator.getCreditTransferIdentificator());
			requestCTStatus.setCreditTransferIdentificator(s_creditTransferIdentificator);
			requestCTStatus.setTerminalIdentificator(creditTransferIdentificator.getConfig().getTerminalIdentificator());
			requestCTStatus.setCreditTransferAmount(decimalFormat.format(transaction.getAmount()));
			int cnt = 0;
			boolean stopWaiting = false;
			while (cnt < 5 && !stopWaiting && !canceled.get()) {
				stopWaiting = true;
				if (Thread.currentThread().isInterrupted()) {
					break; // Izađi iz petlje odmah
				}
				System.out.println("canceled:" + canceled.get());
				if (display.sendText("* IPS QR Skeniraj  * Iznos:" + transaction.getAmount().toString())) {
					if (display.sendQRtext(qrText.getQrText(), transaction.getAmount())) {

						responseStatus = paytenAPI.sendCTStatus(requestCTStatus, token.getSessionToken());
						if (responseStatus != null) {
							if (responseStatus.getStatusCode().equals("82") || responseStatus.getStatusCode().equals("MS03")) {
								stopWaiting = false;
							}
						}

					}
				}
				cnt++;
			}
			display.clearDisplay();
			PosPrinterService printer = new PosPrinterService("EPSON TM-T20III Receipt");
			StringBuilder racun = new StringBuilder();
/*			switch (responseStatus.getStatusCode()){
				case "00":*/
			if (responseStatus.getStatusCode().equals("00")) {

				display.sendText("INSTANT PLACANJE IZVRSENO");
				racun.append(creditTransferIdentificator.getConfig().getCompanyName() + "\r\n");
				racun.append(creditTransferIdentificator.getConfig().getStoreName() + "\r\n");
				racun.append("            \r\n");
				racun.append("INSTANT PLACANJE IZVRSENO            \r\n");
				racun.append("ID: " + requestCTStatus.getCreditTransferIdentificator() + "\r\n");
				racun.append("IZNOS: " + requestCTStatus.getCreditTransferAmount() + "\r\n");
				racun.append("VALUTA: " + creditTransferIdentificator.getConfig().getCurrencyName() + "\r\n");
				racun.append("VREME: "+currentTime()+"\r\n");
				racun.append("            \r\n");
				racun.append(" -          \r\n");
				printer.printAsDocument(racun.toString());
			}
/*					break;
				case "05":
				case "82":	*/
			else {
					if (responseStatus.getStatusCode().equals("EA374") || responseStatus.getStatusCode().equals("TECH")) {
						display.sendText("INSTANT PLACANJE NEUSPESNO, POKUSAJTE PONOVO");
					}
					else
					{
						display.sendText("INSTANT PLACANJE NEUSPESNO");
					}
					racun.append(creditTransferIdentificator.getConfig().getCompanyName() + "\r\n");
					racun.append(creditTransferIdentificator.getConfig().getStoreName() + "\r\n");
					racun.append("            \r\n");
					racun.append("INSTANT PLACANJE NEUSPESNO            \r\n");
					racun.append("VREME: "+currentTime()+"\r\n");
					racun.append("            \r\n");
					racun.append(" -          \r\n");
					printer.printAsDocument(racun.toString());
					//break;
			}
		}

		IPSLogger.log("INFO: scanQR-response CreditTransferIdentificator:"+responseStatus.getCreditTransferIdentificator());
		return responseStatus;
	}

	@POST
	@Path("/cancelRequest")
	@Consumes(MediaType.APPLICATION_JSON)
	public ResponseCTStatus cancelRequest(Transaction transaction) {
		String reqId = "12345";
		boolean tmpCanc = false;
		System.out.println("cancelRequest!");
		canceled.set(true);
		ResponseCTStatus responseStatus = null;
		/*Thread t = runningThreads.get(reqId);
		if (t != null) {
			t.interrupt(); // Ovo šalje signal niti da stane
			return responseStatus;
		}
		return responseStatus;*/
		// tmpCanc = paytenAPI.cancelRequest();
		System.out.println("prosao paytenAPI.cancelRequest()");
		IPSConfig config = new IPSConfig();
		config.loadConfiguration();
		VMaxDisplay display = new VMaxDisplay();
		display.setPort(config.getDisplayPort());
		display.clearDisplay();
/*		try {
			Thread.sleep(500);
		}
		catch (Exception e){

		}
		//canceled.set(true);
		Thread t = runningThreads.get(reqId);
		if (t != null) {
			t.interrupt(); // Ovo šalje signal niti da stane
			return responseStatus;
		}*/
		return responseStatus;
	}


	@POST
	@Path("/showQR")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public ResponseToPay showQR(Transaction transaction) {
		System.out.println("pocetak 1Request showQR");
		ResponseToPay responseStatus = null;
		ResponseToken token = null;
		canceled.set(false);
		//CountDownLatch latch = new CountDownLatch(1); // Koristi ovo za čekanje!
		System.out.println("Request showQR");
		runningThreads.put("12345", Thread.currentThread());
		CreditTransferIdentificator creditTransferIdentificator = null;
		creditTransferIdentificator = CreditTransferIdentificator.getInstace();
		try {

			VMaxDisplay display = new VMaxDisplay();
			//PosDisplay display = new PosDisplay("COM3");
			display.setPort(creditTransferIdentificator.getConfig().getDisplayPort());
			display.sendText("* IPS QR Pokazi  * Iznos:" + transaction.getAmount().toString());
			tasksSemaphore.acquire();
			System.out.println("Request showQR - PROSAO SEMAFOR");
			Platform.runLater(() -> {
				try {
					//tasksSemaphore.acquire();
					System.out.println("Request showQR - PRE POKRETANJA DIJALOGA");
					requestToPay = showInputDialog();
					tasksSemaphore.release();

				} catch (Exception ex) {
					System.out.println("greska");
				} finally {
					//latch.countDown(); // Javlja Tomcat niti da je dijalog gotov
					tasksSemaphore.release();
				}
			});
			//requestToPay=showInputDialog();

			tasksSemaphore.acquire();
			// Čekaj da korisnik završi u dijalogu
			System.out.println("Request showQR - pre latch");
			//latch.await();
			System.out.println("Request showQR -posle latch");
			if (requestToPay != null) {
				DecimalFormatSymbols decimalFormatSymbols = new DecimalFormatSymbols();
				decimalFormatSymbols.setDecimalSeparator(',');
				DecimalFormat decimalFormat = new DecimalFormat("#,##0.00", decimalFormatSymbols);
				decimalFormat.setGroupingUsed(false);
/*				CreditTransferIdentificator creditTransferIdentificator = null;
				creditTransferIdentificator = CreditTransferIdentificator.getInstace();*/
				requestToPay.setCreditTransferIdentificator(creditTransferIdentificator.getCreditTransferIdentificator());
				requestToPay.setTerminalIdentificator(creditTransferIdentificator.getConfig().getTerminalIdentificator());
				requestToPay.setCreditTransferAmount(decimalFormat.format(transaction.getAmount()));
				requestToPay.setCreditTransferAmountCurrency(creditTransferIdentificator.getConfig().getCurrencyID());

				//tasksSemaphore.acquire();
				System.out.println("pustio ga semafor");
				requestToken = new RequestToken();
				requestToken.setUserId(creditTransferIdentificator.getConfig().getUserID());
				requestToken.setTId(creditTransferIdentificator.getConfig().getTerminalIdentificator());
				token = paytenAPI.sendGenerateToken(requestToken);
				int cnt = 0;
				boolean stopWaiting = false;
				while (cnt < 5 && !stopWaiting && !canceled.get()) {
					stopWaiting = true;
					if (Thread.currentThread().isInterrupted()) {
						break; // Izađi iz petlje odmah
					}
					Thread.sleep(1500);
					responseStatus = paytenAPI.sendRequestToPay(requestToPay, token.getSessionToken());
					if (responseStatus != null) {
						if (responseStatus.getStatusCode().equals("82") || responseStatus.getStatusCode().equals("MS03")) {

							stopWaiting = false;

						}
					}
					cnt++;
				}
/*

				// Odkomentarisati za TEST
				responseStatus= new ResponseToPay();
				responseStatus.setStatusCode("00");
				responseStatus.setCreditTransferIdentificator(requestToPay.getCreditTransferIdentificator());
				responseStatus.setTerminalIdentificator(requestToPay.getTerminalIdentificator());

*/
				PosPrinterService printer = new PosPrinterService("EPSON TM-T20III Receipt");
				StringBuilder racun = new StringBuilder();
/*			switch (responseStatus.getStatusCode()){
				case "00":*/
				if (responseStatus.getStatusCode().equals("00")) {

					display.sendText("INSTANT PLACANJE IZVRSENO");
					racun.append(creditTransferIdentificator.getConfig().getCompanyName() + "\r\n");
					racun.append(creditTransferIdentificator.getConfig().getStoreName() + "\r\n");
					racun.append("            \r\n");
					racun.append("INSTANT PLACANJE IZVRSENO            \r\n");
					racun.append("RP: " + requestToPay.getCreditTransferIdentificator() + "\r\n");
					racun.append("IZNOS: " + requestToPay.getCreditTransferAmount() + "\r\n");
					racun.append("VALUTA: " + creditTransferIdentificator.getConfig().getCurrencyName() + "\r\n");
					racun.append("VREME: "+currentTime()+"\r\n");
					racun.append("            \r\n");
					racun.append(" -          \r\n");

					printer.printAsDocument(racun.toString());
				}
/*					break;
				case "05":
				case "82":	*/
				else {
						if (responseStatus.getStatusCode().equals("EA374") || responseStatus.getStatusCode().equals("TECH")) {
							display.sendText("INSTANT PLACANJE NEUSPESNO, POKUSAJTE PONOVO");
						}
						else
						{
							display.sendText("INSTANT PLACANJE NEUSPESNO");
						}
						racun.append(creditTransferIdentificator.getConfig().getCompanyName() + "\r\n");
						racun.append(creditTransferIdentificator.getConfig().getStoreName() + "\r\n");
						racun.append("            \r\n");
						racun.append("INSTANT PLACANJE NEUSPESNO            \r\n");
						racun.append("VREME: "+currentTime()+"\r\n");
						racun.append("            \r\n");
						racun.append(" -          \r\n");
						printer.printAsDocument(racun.toString());
						//break;
				}

				tasksSemaphore.release();
			}
			else
			{
				display.sendText("NEISPRAVAN IPS QR KOD");
				responseStatus = new ResponseToPay();
				responseStatus.setStatusCode("998");
				responseStatus.setStatusDescription("CANCELED");
			}
		} catch (Exception ex) {
			System.out.println("greska");
		}
		//	}


		return responseStatus;
	}


	@POST
	@Path("/paymentReturn")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public ResponsePaymentReturn paymentReturn(Transaction transaction) {
		ResponsePaymentReturn responseStatus = null;
		ResponseToken token = null;
		System.out.println("paymentReturn");
		CreditTransferIdentificator creditTransferIdentificator = null;
		creditTransferIdentificator = CreditTransferIdentificator.getInstace();
		//String s_creditTransferIdentificator=creditTransferIdentificator.getCreditTransferIdentificator();
		System.out.println(transaction.getAmount());

		requestToken = new RequestToken();
		requestToken.setUserId(creditTransferIdentificator.getConfig().getUserID());
		requestToken.setTId(creditTransferIdentificator.getConfig().getTerminalIdentificator());
		token = paytenAPI.sendGenerateToken(requestToken);
		if (token != null) {
			DecimalFormatSymbols decimalFormatSymbols = new DecimalFormatSymbols();
			decimalFormatSymbols.setDecimalSeparator(',');
			//CreditTransferIdentificator creditTransferIdentificator=null;
			DecimalFormat decimalFormat = new DecimalFormat("#,##0.00", decimalFormatSymbols);
			decimalFormat.setGroupingUsed(false);

			RequestPaymentReturn requestPaymentReturn = new RequestPaymentReturn();
			//creditTransferIdentificator=CreditTransferIdentificator.getInstace();
			//requestCTStatus.setCreditTransferIdentificator("IPS5000125028000001");
			requestPaymentReturn.setCreditTransferIdentificator(transaction.getCreditTransferIdentificator());
			requestPaymentReturn.setTerminalIdentificator(creditTransferIdentificator.getConfig().getTerminalIdentificator());
			requestPaymentReturn.setCreditTransferAmount(decimalFormat.format(transaction.getAmount()));
			responseStatus = paytenAPI.sendPaymentReturn(requestPaymentReturn, token.getSessionToken());
		}

		return responseStatus;
	}

	@DELETE
	@Path("/{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Example deleteExampleById(@PathParam("id") int id) {
		return examples.remove(id - 1);
	}

	// Method to show an InputDialog
/*
	private RequestToPay showInputDialog() {
		 String result=null;
		System.out.println("showInputDialog");
		RequestToPay lrequestToPay=null;
*/
/*
		TextInputDialog dialog = new TextInputDialog();
		dialog.setTitle("Ocitatajte QR kod");
		dialog.setHeaderText("QR kod:");
		dialog.setContentText("QR kod:");
		dialog.getDialogPane().setStyle("-fx-padding: 20px;");

		// Učitaj svoju sliku (putanja treba da bude ispravna u resursima)
		Image image = new Image(getClass().getResourceAsStream("/IPS48.png"));
		ImageView imageView = new ImageView(image);

		Stage stage = (Stage) dialog.getDialogPane().getScene().getWindow();
		stage.getIcons().add(new Image(getClass().getResourceAsStream("/IPS48.png")));

		imageView.setFitHeight(48);
		imageView.setFitWidth(48);

		dialog.setGraphic(imageView);


		PasswordField qrField = new PasswordField();
		qrField.setPromptText("IPS QR code");
		qrField.setMinSize(400,50);
		dialog.getDialogPane().setContent(qrField);
		//dialog.getDialogPane().setFocusTraversable(false);

		stage.setAlwaysOnTop(true);
*//*

*/
/*
		stage.toFront();
		stage.requestFocus();*//*
*/
/*


		dialog.setOnShown(event -> {
			Platform.runLater(() -> {
				stage.requestFocus();
				qrField.requestFocus();
			});
			new Thread(() -> {
				try {
					Thread.sleep(200); // 200ms je dovoljno da OS registruje prozor
					Platform.runLater(() -> {
						if (!qrField.isFocused()) {
							stage.toFront();
							qrField.requestFocus();
						}
					});
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}).start();
		});

		 stage.setIconified(true);
		 stage.setIconified(false);
		Optional<String> resultQRcode = dialog.showAndWait();
		dialog.getDialogPane().requestFocus();
		qrField.requestFocus();
		if (resultQRcode.isPresent()) {
			String scannedQR = qrField.getText();
			System.out.println("IscitaniQR: " + scannedQR);
			lrequestToPay.readFromQRtext(scannedQR);
		}

*//*

// Da bi izbegao problem sa TextInputDialog skrivenim poljem,
// preporuka je običan Dialog, ali evo popravke za tvoj:

		if (!isDialogOpen) {

			Platform.runLater(() -> {
				isDialogOpen = true;
				try {
					TextInputDialog dialog = new TextInputDialog();
					dialog.setTitle("Ocitatajte QR kod");
					dialog.getDialogPane().setStyle("-fx-padding: 20px;");

					// Podesi sliku i ostalo...
					Image image = new Image(getClass().getResourceAsStream("/IPS48.png"));
					ImageView imageView = new ImageView(image);
					imageView.setFitHeight(48);
					imageView.setFitWidth(48);
					dialog.setGraphic(imageView);

					PasswordField qrField = new PasswordField();
					qrField.setPromptText("IPS QR code");
					qrField.setMinSize(400, 50);
					dialog.getDialogPane().setContent(qrField);

					Stage stage = (Stage) dialog.getDialogPane().getScene().getWindow();
					stage.getIcons().add(image);
					stage.setAlwaysOnTop(true);

					// KLJUČ ZA FOKUS:
					dialog.setOnShown(event -> {
						// Prvo dovedi prozor u prvi plan (nivo OS-a)
						stage.toFront();
						stage.requestFocus();

						// Sačekaj 300ms da Windows "shvati" da je ovo aktivna aplikacija
						PauseTransition delay = new PauseTransition(Duration.millis(300));
						delay.setOnFinished(e -> {
							qrField.requestFocus();
							// "Double-tap" fokus za svaki slučaj
							Platform.runLater(() -> qrField.requestFocus());
						});
						delay.play();
					});

					// Dodajemo Enter taster podršku za PasswordField
					qrField.setOnAction(e -> {
						// Simuliraj pritisak na OK dugme
						Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
						okBtn.fire();
					});

					Optional<String> resultQRcode = dialog.showAndWait();
					if (resultQRcode.isPresent()) {
						String scannedQR = qrField.getText();
						lrequestToPay.readFromQRtext(scannedQR);
					}
				} finally {
					isDialogOpen = false;
				}
			});
		}

	return lrequestToPay;
	}
*/
	private RequestToPay showInputDialog() {
		String result = null;
		System.out.println("showInputDialog");
		RequestToPay lrequestToPay = new RequestToPay();
		// RequestToPay lrequestToPay=null;
		TextInputDialog dialog = new TextInputDialog();
		dialog.setTitle("Ocitatajte QR kod");
		dialog.setHeaderText("QR kod:");
		dialog.setContentText("QR kod:");
		dialog.getDialogPane().setStyle("-fx-padding: 20px;");

		// Učitaj svoju sliku (putanja treba da bude ispravna u resursima)
		Image image = new Image(getClass().getResourceAsStream("/IPSlogo105x80transparent.png"));
		ImageView imageView = new ImageView(image);

		Stage stage = (Stage) dialog.getDialogPane().getScene().getWindow();
		stage.getIcons().add(new Image(getClass().getResourceAsStream("/IPSlogo105x80transparent.png")));


// Podesi veličinu slike da ne bude prevelika
		imageView.setFitHeight(48);
		imageView.setFitWidth(48);

// Postavi sliku u dijalog
		dialog.setGraphic(imageView);


		// Kreiramo PasswordField
		PasswordField qrField = new PasswordField();
		qrField.setPromptText("IPS QR code");
		qrField.setMinSize(400, 50);
		// Postavljamo PasswordField kao sadržaj dijaloga
		dialog.getDialogPane().setContent(qrField);
// --- KLJUČNI DEO ZA FOKUS ---
		//	Stage stage = (Stage) dialog.getDialogPane().getScene().getWindow();

		// 1. Postavlja prozor iznad svih ostalih (System-wide)
		stage.setAlwaysOnTop(true);

		// 2. Primorava Windows da "skrene pažnju" na ovaj prozor
		stage.toFront();
// Opciono: Fokusirajte polje čim se otvori

		Platform.runLater(() -> qrField.requestFocus());

/*			TextField field = dialog.getEditor();
			field.requestFocus();
			field.setMinSize(400,50);*/
/*		dialog.setOnShown( sevt ->{
			System.out.println("showing: " + dialog.isShowing() + ", " + dialog.getX());
			dialog.getDialogPane().toFront();
			dialog.getDialogPane().requestFocus();

			TextField field = dialog.getEditor();
			field.requestFocus();
			field.setMinSize(400,50);
			System.out.println(field.isFocused());
		});
		dialog.showAndWait().ifPresent(scannedQR -> {
			lrequestToPay.readFromQRtext(scannedQR);

		});*/

		Optional<String> resultQRcode = dialog.showAndWait();

		if (resultQRcode.isPresent()) {
			String scannedQR = qrField.getText();
			System.out.println("IscitaniQR: " + scannedQR);
			boolean validQR=lrequestToPay.readFromQRtext(scannedQR);
			System.out.println("lrequestToPay.readFromQRtext(scannedQR): "+validQR);
			if (!validQR)
			{
				System.out.println("NEISPRAVAN IPS QR code");
				lrequestToPay=null;
			}
		}

		//tasksSemaphore.release();
		return lrequestToPay;
	}


	private void convertQRtext(String QRtext) {

		RequestToPay requestToPay = new RequestToPay();
		String[] splitString = QRtext.split("\\|");
		for (String s : splitString) {
			//Do your stuff here
			System.out.println(s);
			String[] tmpString = s.split(":");

			switch (tmpString[0]) {
				case "O":
					requestToPay.setDebtorAccountNumber(tmpString[1]);
					break;
				case "P":
					requestToPay.setDebtorName(tmpString[1]);
					break;
				case "RK":
					requestToPay.setDebtorReference(tmpString[1]);
					break;
				case "JS":
					requestToPay.setOneTimeCode(tmpString[1]);
					break;
			}

		}

		tasksSemaphore.release();

	}

	private String currentTime()
	{
		long unixNow = new Date().getTime();
		ZonedDateTime zonedDate = ZonedDateTime.ofInstant(Instant.ofEpochMilli(unixNow), ZoneId.systemDefault());
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm:ss");
		return zonedDate.format(formatter);
	}
}