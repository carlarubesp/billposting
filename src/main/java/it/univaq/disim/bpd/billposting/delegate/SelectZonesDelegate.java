package it.univaq.disim.bpd.billposting.delegate;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.univaq.disim.bpd.billposting.model.Zone;
import it.univaq.disim.bpd.billposting.service.ZoneSelectionService;
import com.fasterxml.jackson.core.type.TypeReference;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.camunda.spin.Spin.JSON;

@Component("selectZonesDelegate")
public class SelectZonesDelegate implements JavaDelegate {

    @Autowired
    private ZoneSelectionService zoneSelectionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void execute(DelegateExecution execution) throws Exception {

        String allZonesResponse = (String) execution.getVariable("allZonesResponse");
        List<String> cities = (List<String>) execution.getVariable("cities");
        Map<String, Double> maxPrices = (Map<String, Double>) execution.getVariable("maxPrices");
        String strategy = (String) execution.getVariable("strategy");
        if (strategy == null) strategy = "expensive";

        List<Zone> allZones = objectMapper.readValue(
                allZonesResponse,
                new TypeReference<List<Zone>>() {}
        );

        Map<String, List<Zone>> selectedZonesMap =
                zoneSelectionService.selectZones(allZones, cities, maxPrices, strategy);

        double totalPrice = zoneSelectionService.calculateTotalPrice(selectedZonesMap);

        List<Map<String, Object>> flatList = selectedZonesMap.values().stream()
                .flatMap(List::stream)
                .map(zone -> {
                    Map<String, Object> entry = new LinkedHashMap<>();
                    entry.put("id", zone.getId());
                    entry.put("city", zone.getCity());
                    return entry;
                })
                .collect(Collectors.toList());

        String flatJson = objectMapper.writeValueAsString(flatList);
        execution.setVariable("selectedZonesList", JSON(flatJson));
        execution.setVariable("selectedZonesResponse",
                objectMapper.writeValueAsString(selectedZonesMap));
        execution.setVariable("totalPrice", totalPrice);
    }
}