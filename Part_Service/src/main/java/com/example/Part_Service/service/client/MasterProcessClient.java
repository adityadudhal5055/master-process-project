package com.example.Part_Service.service.client;

import com.example.Part_Service.dto.MasterProcessNode;
import com.example.Part_Service.exception.BusinessValidationException;
import com.example.Part_Service.exception.ExternalServiceException;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.StreamSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
@RequiredArgsConstructor
public class MasterProcessClient {

    private final WebClient masterProcessWebClient;

    public List<MasterProcessNode> fetchProcessTree(String processId) {
        try {
            JsonNode root = masterProcessWebClient.get()
                    .uri("/api/manufacturing/processes/{processId}/tree", processId)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            if (root == null || root.isNull()) {
                throw new BusinessValidationException("Process id " + processId + " was not found in Master Process Service");
            }

            return extractProcessNodes(root);
        } catch (WebClientResponseException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new BusinessValidationException("Process id " + processId + " was not found in Master Process Service");
            }
            throw new ExternalServiceException("Master Process Service returned error " + ex.getStatusCode().value());
        } catch (BusinessValidationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ExternalServiceException("Unable to connect to Master Process Service");
        }
    }

    private List<MasterProcessNode> extractProcessNodes(JsonNode root) {
        if (root.isArray()) {
            return StreamSupport.stream(root.spliterator(), false)
                    .map(this::toNode)
                    .toList();
        }

        JsonNode processFlow = firstExisting(root, "processFlow", "operations", "children");
        if (processFlow != null && processFlow.isArray() && isProcessContainer(root)) {
            return StreamSupport.stream(processFlow.spliterator(), false)
                    .map(this::toNode)
                    .toList();
        }

        return List.of(toNode(root));
    }

    private MasterProcessNode toNode(JsonNode json) {
        List<MasterProcessNode> children = new ArrayList<>();
        JsonNode childArray = firstExisting(json, "children", "processFlow", "operations", "subProcesses", "subOperations");
        if (childArray != null && childArray.isArray()) {
            childArray.forEach(child -> children.add(toNode(child)));
        }

        return new MasterProcessNode(
                textValue(json, "operationId", "id", "processId"),
                textValue(json, "operationName", "name", "processName"),
                intValue(json, "sequenceNo", "sequence", "sortOrder"),
                textValue(json, "executionType"),
                textValue(json, "dependencyType"),
                children
        );
    }

    private boolean isProcessContainer(JsonNode json) {
        return firstExisting(json, "processName", "expectedTimeMs", "description") != null
                && firstExisting(json, "executionType", "dependencyType", "sequenceNo") == null;
    }

    private JsonNode firstExisting(JsonNode json, String... fields) {
        for (String field : fields) {
            JsonNode value = json.get(field);
            if (value != null && !value.isNull()) {
                return value;
            }
        }
        return null;
    }

    private String textValue(JsonNode json, String... fields) {
        JsonNode value = firstExisting(json, fields);
        return value == null ? null : value.asText();
    }

    private Integer intValue(JsonNode json, String... fields) {
        JsonNode value = firstExisting(json, fields);
        return value == null || !value.canConvertToInt() ? null : value.asInt();
    }
}
