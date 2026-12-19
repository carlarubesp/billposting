package it.univaq.disim.bpd.billposting.api;

import it.univaq.disim.bpd.billposting.api.dto.DecisionRequestDTO;
import it.univaq.disim.bpd.billposting.api.dto.DecisionResponseDTO;
import it.univaq.disim.bpd.billposting.exception.ResourceNotFoundException;
import it.univaq.disim.bpd.billposting.model.Bill;
import java.util.*;
import javax.validation.Valid;
import org.camunda.bpm.engine.HistoryService;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.history.HistoricVariableInstance;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class DecisionController {

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private HistoryService historyService;

    @PostMapping("/decision")
    public ResponseEntity<DecisionResponseDTO> sendDecision(@Valid @RequestBody DecisionRequestDTO dto) {

        ProcessInstance instance = runtimeService
                .createProcessInstanceQuery()
                .variableValueEquals("requestId", dto.getRequestId())
                .singleResult();

        if (instance == null) {
            throw new ResourceNotFoundException(
                    "No active process instance found for requestId: " + dto.getRequestId());
        }

        String instanceId = instance.getId();

        runtimeService
                .createMessageCorrelation("DecisionMessage")
                .processInstanceVariableEquals("requestId", dto.getRequestId())
                .setVariable("decision", dto.getDecision())
                .correlate();

        DecisionResponseDTO response = new DecisionResponseDTO();

        if ("confirm".equals(dto.getDecision())) {
            HistoricVariableInstance billVar = historyService
                    .createHistoricVariableInstanceQuery()
                    .processInstanceId(instanceId)
                    .variableName("bill")
                    .singleResult();

            Bill bill = (Bill) billVar.getValue();
            response.setAccountHolder(bill.getAccountHolder());
            response.setInvoiceNumber(bill.getInvoiceNumber());
            response.setAmountDue(bill.getAmountDue());
        }

        return ResponseEntity.ok(response);
    }
}
