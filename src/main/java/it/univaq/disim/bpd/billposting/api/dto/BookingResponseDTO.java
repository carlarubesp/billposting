package it.univaq.disim.bpd.billposting.api.dto;

import it.univaq.disim.bpd.billposting.model.Zone;

import java.util.List;
import java.util.Map;

public class BookingResponseDTO {

    private String requestId;
    private Map<String, List<Zone>> selectedZones;
    private Double totalPrice;

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public Map<String, List<Zone>> getSelectedZones() {
        return selectedZones;
    }

    public void setSelectedZones(Map<String, List<Zone>> selectedZones) {
        this.selectedZones = selectedZones;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }
}