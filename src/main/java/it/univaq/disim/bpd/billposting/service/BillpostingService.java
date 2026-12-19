package it.univaq.disim.bpd.billposting.service;

import static org.camunda.spin.Spin.JSON;
import static org.camunda.spin.Spin.XML;

import it.univaq.disim.bpd.billposting.exception.BusinessProcessException;
import it.univaq.disim.bpd.billposting.model.Bill;
import it.univaq.disim.bpd.billposting.model.User;
import org.camunda.spin.xml.SpinXmlElement;
import org.springframework.stereotype.Service;

@Service("billpostingService")
public class BillpostingService {

    private static final String SOAP_NS = "http://schemas.xmlsoap.org/soap/envelope/";
    private static final String POS_NS = "http://disim.univaq.it/services/postingservice";

    public User parseUser(String response) {
        try {
            return JSON(response).mapTo(User.class);
        } catch (Exception e) {
            throw new BusinessProcessException("Failed to parse User JSON response.", e);
        }
    }

    public String extractRequestId(String response) {
        try {
            return XML(response)
                    .childElement(SOAP_NS, "Body")
                    .childElement(POS_NS, "availabilityResponse")
                    .childElement(POS_NS, "requestId")
                    .textContent();
        } catch (Exception e) {
            throw new BusinessProcessException("Failed to extract requestId from XML response.", e);
        }
    }

    public Bill parseBill(String response) {
        try {
            SpinXmlElement billElement = XML(response)
                    .childElement(SOAP_NS, "Body")
                    .childElement(POS_NS, "confirmationResponse")
                    .childElement(POS_NS, "bill");

            Bill bill = new Bill();
            bill.setAccountHolder(
                    billElement.childElement(POS_NS, "accountHolder").textContent());
            bill.setInvoiceNumber(
                    billElement.childElement(POS_NS, "invoiceNumber").textContent());
            String amountDueStr = billElement.childElement(POS_NS, "amountDue").textContent();
            bill.setAmountDue(Double.parseDouble(amountDueStr));

            return bill;
        } catch (NumberFormatException e) {
            throw new BusinessProcessException("Invalid numeric format for amountDue in the bill.", e);
        } catch (Exception e) {
            throw new BusinessProcessException("Failed to parse Bill from XML response.", e);
        }
    }
}
