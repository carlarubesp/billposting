package it.univaq.disim.bpd.billposting.api;

import it.univaq.disim.bpd.billposting.api.dto.BookingRequestDTO;
import it.univaq.disim.bpd.billposting.api.dto.BookingResponseDTO;
import it.univaq.disim.bpd.billposting.exception.BusinessProcessException;
import it.univaq.disim.bpd.billposting.model.Zone;
import org.camunda.bpm.engine.ProcessEngineException;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api")
public class BillpostingController {

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private ObjectMapper objectMapper;

    @PostMapping("/request")
    public ResponseEntity<BookingResponseDTO> requestAvailability(
            @Valid @RequestBody BookingRequestDTO dto) { // Eliminado "throws Exception"

        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("username",     dto.getUsername());
            variables.put("posterFormat", dto.getPosterFormat());
            variables.put("cities",       new ArrayList<>(dto.getCities()));
            variables.put("maxPrices",    new HashMap<>(dto.getMaxPrices()));
            variables.put("strategy",     dto.getStrategy());

            ProcessInstance instance = runtimeService.startProcessInstanceByMessage(
                    "RequestAvailabilityMessage",
                    variables
            );

            String requestId = (String) runtimeService.getVariable(instance.getId(), "requestId");
            String selectedZonesJson = (String) runtimeService.getVariable(instance.getId(), "selectedZonesResponse");
            Double totalPrice = (Double) runtimeService.getVariable(instance.getId(), "totalPrice");

            if (requestId == null || selectedZonesJson == null) {
                throw new BusinessProcessException("Incomplete data returned from the business process.");
            }

            Map<String, List<Zone>> selectedZones = objectMapper.readValue(
                    selectedZonesJson,
                    new TypeReference<Map<String, List<Zone>>>() {}
            );

            BookingResponseDTO response = new BookingResponseDTO();
            response.setRequestId(requestId);
            response.setSelectedZones(selectedZones);
            response.setTotalPrice(totalPrice != null ? totalPrice : 0.0);

            return ResponseEntity.ok(response);

        } catch (JsonProcessingException e) {
            throw new BusinessProcessException("Failed to process selected zones data.", e);
        } catch (ProcessEngineException e) {
            throw new BusinessProcessException("Error executing the business process workflow.", e);
        }
    }
}