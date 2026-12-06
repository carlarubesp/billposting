package it.univaq.disim.bpd.billposting.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.io.Serializable;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "accountHolder",
        "invoiceNumber",
        "amountDue"
})
public class Bill implements Serializable {

    private static final long serialVersionUID = 1L;

    @JsonProperty("accountHolder")
    private String accountHolder;
    @JsonProperty("invoiceNumber")
    private String invoiceNumber;
    @JsonProperty("amountDue")
    private Double amountDue;

    @JsonProperty("accountHolder")
    public String getAccountHolder() {
        return accountHolder;
    }

    @JsonProperty("accountHolder")
    public void setAccountHolder(String accountHolder) {
        this.accountHolder = accountHolder;
    }

    @JsonProperty("invoiceNumber")
    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    @JsonProperty("invoiceNumber")
    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    @JsonProperty("amountDue")
    public Double getAmountDue() {
        return amountDue;
    }

    @JsonProperty("amountDue")
    public void setAmountDue(Double amountDue) {
        this.amountDue = amountDue;
    }
}