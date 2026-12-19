package it.univaq.disim.bpd.billposting.api.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

public class DecisionRequestDTO {

    @NotBlank(message = "Request ID is required")
    private String requestId;

    @NotBlank(message = "Decision is required")
    @Pattern(regexp = "confirm|cancel", message = "Decision must be 'confirm' or 'cancel'")
    private String decision;

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }
}
