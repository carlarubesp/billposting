package it.univaq.disim.bpd.billposting.service;

import it.univaq.disim.bpd.billposting.model.Zone;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ZoneSelectionService {

    public Map<String, List<Zone>> selectZones(
            List<Zone> allZones,
            List<String> cities,
            Map<String, Double> maxPrices,
            String strategy) {

        Map<String, List<Zone>> result = new LinkedHashMap<>();

        for (String city : cities) {
            double maxPrice = maxPrices.getOrDefault(city, 0.0);

            List<Zone> cityZones = allZones.stream()
                    .filter(z -> z.getCity().equals(city))
                    .collect(Collectors.toList());

            if ("cheap".equalsIgnoreCase(strategy)) {
                cityZones.sort(Comparator.comparingDouble(Zone::getPrice));
            } else {
                cityZones.sort(Comparator.comparingDouble(Zone::getPrice).reversed());
            }

            List<Zone> selected = new ArrayList<>();
            double total = 0.0;

            for (Zone zone : cityZones) {
                if (total + zone.getPrice() <= maxPrice) {
                    selected.add(zone);
                    total += zone.getPrice();
                }
            }

            result.put(city, selected);
        }

        return result;
    }

    public double calculateTotalPrice(Map<String, List<Zone>> selectedZones) {
        return selectedZones.values().stream()
                .flatMap(List::stream)
                .mapToDouble(Zone::getPrice)
                .sum();
    }
}