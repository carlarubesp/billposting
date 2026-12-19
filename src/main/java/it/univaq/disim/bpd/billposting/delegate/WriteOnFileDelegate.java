package it.univaq.disim.bpd.billposting.delegate;

import it.univaq.disim.bpd.billposting.model.Bill;
import it.univaq.disim.bpd.billposting.model.User;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("writeOnFileDelegate")
public class WriteOnFileDelegate implements JavaDelegate {

    private static final String FOLDER_PATH = "src/main/resources/requests";

    @Override
    public void execute(DelegateExecution execution) throws Exception {

        String requestId = (String) execution.getVariable("requestId");
        User user = (User) execution.getVariable("user");
        Bill bill = (Bill) execution.getVariable("bill");
        String posterFormat = (String) execution.getVariable("posterFormat");
        String strategy = (String) execution.getVariable("strategy");

        String selectedZonesResponse = (String) execution.getVariable("selectedZonesResponse");

        // Create requests folder if it doesn't exist
        Path directory = Paths.get(FOLDER_PATH);
        if (!Files.exists(directory)) {
            Files.createDirectories(directory);
        }

        String fileName = "request_" + requestId + ".txt";
        Path filePath = directory.resolve(fileName);

        StringBuilder content = new StringBuilder();
        content.append("BILLPOSTING REQUEST CONFIRMATION\n");

        content.append("REQUEST INFO\n");
        content.append("- Request ID: ").append(requestId).append("\n");
        content.append("- Poster Format: ").append(posterFormat).append("\n");
        content.append("- Strategy Used: ")
                .append(strategy != null ? strategy : "expensive")
                .append("\n");
        content.append("- Date: ")
                .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                .append("\n\n");

        if (user != null) {
            content.append("USER INFO\n");
            content.append("- Username: ").append(user.getUsername()).append("\n");
            content.append("- Name: ")
                    .append(user.getName())
                    .append(" ")
                    .append(user.getSurname())
                    .append("\n");
            content.append("- Email: ").append(user.getEmail()).append("\n");
            content.append("- Tax Code: ").append(user.getTaxCode()).append("\n\n");
        }

        if (bill != null) {
            content.append("BILL INFO\n");
            content.append("- Account Holder: ").append(bill.getAccountHolder()).append("\n");
            content.append("- Invoice Number: ").append(bill.getInvoiceNumber()).append("\n");
            content.append(String.format("- Amount Due: %.2f €\n\n", bill.getAmountDue()));
        }

        content.append("SELECTED ZONES (JSON)\n");
        content.append(selectedZonesResponse).append("\n");

        // Write content in the file
        Files.write(
                filePath,
                content.toString().getBytes(),
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);
    }
}
