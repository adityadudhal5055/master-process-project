package com.example.masterservice.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ManufacturingWorkflowControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsAndReadsProcessHierarchy() throws Exception {
        String cuttingId = createOperation("Cutting", "Cutting operation");
        String packagingId = createOperation("Packaging", "Packaging operation");
        String abcId = createOperation("ABC", "ABC child operation");
        String xyzId = createOperation("XYZ", "XYZ grand child operation");

        String createProcessRequest = """
                {
                  "name": "PRC 307 Manufacturing",
                  "description": "Main manufacturing process",
                  "expectedTimeMs": 3600000
                }
                """;

        MvcResult processResult = mockMvc.perform(post("/api/manufacturing/processes")
                        .contentType(MediaType.APPLICATION_JSON)
                .content(createProcessRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(startsWith("process-")))
                .andExpect(jsonPath("$.expectedTimeMs").value(3600000))
                .andExpect(jsonPath("$.operations", hasSize(0)))
                .andReturn();

        String processId = com.jayway.jsonpath.JsonPath.read(processResult.getResponse().getContentAsString(), "$.id");
        attachRoot(processId, cuttingId, 1);
        MvcResult packagingResult = attachRoot(processId, packagingId, 2);
        String packagingMappingId = com.jayway.jsonpath.JsonPath.read(
                packagingResult.getResponse().getContentAsString(),
                "$.operations[1].id"
        );

        MvcResult abcResult = attachChild(processId, packagingMappingId, abcId, 1, "ALL");
        String abcMappingId = com.jayway.jsonpath.JsonPath.read(
                abcResult.getResponse().getContentAsString(),
                "$.operations[1].children[0].id"
        );

        attachChild(processId, abcMappingId, xyzId, 1, "ANY");

        mockMvc.perform(get("/api/manufacturing/processes/{processId}/tree", processId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(processId))
                .andExpect(jsonPath("$.operations", hasSize(2)))
                .andExpect(jsonPath("$.operations[0].id").value("op-001"))
                .andExpect(jsonPath("$.operations[0].name").value("Cutting"))
                .andExpect(jsonPath("$.operations[1].id").value("op-002"))
                .andExpect(jsonPath("$.operations[1].name").value("Packaging"))
                .andExpect(jsonPath("$.operations[1].children[0].id").value("op-002-001"))
                .andExpect(jsonPath("$.operations[1].children[0].name").value("ABC"))
                .andExpect(jsonPath("$.operations[1].children[0].children[0].id").value("op-002-001-001"))
                .andExpect(jsonPath("$.operations[1].children[0].children[0].name").value("XYZ"));
    }

    @Test
    void exposesOpenApiDocs() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Master Process Service API"))
                .andExpect(jsonPath("$.paths['/api/manufacturing/operations']").exists())
                .andExpect(jsonPath("$.paths['/api/manufacturing/processes']").exists())
                .andExpect(jsonPath("$.paths['/api/manufacturing/processes/{processId}/operations']").exists())
                .andExpect(jsonPath("$.paths['/api/manufacturing/processes/{processId}/operations/children']").exists())
                .andExpect(jsonPath("$.paths['/api/manufacturing/processes/{processId}/tree']").exists())
                .andExpect(jsonPath("$.paths['/api/processes']").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/operations']").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/manufacturing/processes/operations']").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/manufacturing/operations/children']").doesNotExist());
    }

    @Test
    void rejectsRootOperationReuseAsChildInSameProcess() throws Exception {
        String laserCuttingId = createOperation("Laser Cutting", "Laser cutting operation");
        String loadMaterialId = createOperation("Load Material", "Load material operation");
        String processId = createProcess("Laser Process");

        attachRoot(processId, laserCuttingId, 1);
        MvcResult loadMaterialResult = attachRoot(processId, loadMaterialId, 2);
        String loadMaterialNodeId = com.jayway.jsonpath.JsonPath.read(
                loadMaterialResult.getResponse().getContentAsString(),
                "$.operations[1].id"
        );

        expectChildRejected(
                processId,
                loadMaterialNodeId,
                laserCuttingId,
                1,
                "Duplicate operation detected. Operation 'Laser Cutting' is already present in this process."
        );
    }

    @Test
    void rejectsChildOperationReuseAnywhereInSameProcess() throws Exception {
        String loadMaterialId = createOperation("Load Material", "Load material operation");
        String packagingId = createOperation("Packaging", "Packaging operation");
        String grindingId = createOperation("Grinding", "Grinding operation");
        String processId = createProcess("Reuse Process");

        MvcResult loadMaterialResult = attachRoot(processId, loadMaterialId, 1);
        MvcResult packagingResult = attachRoot(processId, packagingId, 2);
        String loadMaterialNodeId = com.jayway.jsonpath.JsonPath.read(
                loadMaterialResult.getResponse().getContentAsString(),
                "$.operations[0].id"
        );
        String packagingNodeId = com.jayway.jsonpath.JsonPath.read(
                packagingResult.getResponse().getContentAsString(),
                "$.operations[1].id"
        );

        attachChild(processId, loadMaterialNodeId, grindingId, 1, "SEQUENTIAL");

        expectChildRejected(
                processId,
                packagingNodeId,
                grindingId,
                1,
                "Duplicate operation detected. Operation 'Grinding' is already present in this process."
        );
    }

    @Test
    void rejectsDuplicateChildOperationUnderSameParent() throws Exception {
        String loadMaterialId = createOperation("Load Material", "Load material operation");
        String verifyProgramId = createOperation("Verify Program Version", "Verify program version operation");
        String processId = createProcess("Duplicate Child Process");

        MvcResult loadMaterialResult = attachRoot(processId, loadMaterialId, 1);
        String loadMaterialNodeId = com.jayway.jsonpath.JsonPath.read(
                loadMaterialResult.getResponse().getContentAsString(),
                "$.operations[0].id"
        );

        attachChild(processId, loadMaterialNodeId, verifyProgramId, 1, "SEQUENTIAL");

        expectChildRejected(
                processId,
                loadMaterialNodeId,
                verifyProgramId,
                2,
                "Operation 'Verify Program Version' is already added under parent operation 'Load Material'."
        );
    }

    @Test
    void rejectsAncestorOperationReuseInDescendantNode() throws Exception {
        String laserCuttingId = createOperation("Laser Cutting", "Laser cutting operation");
        String loadMaterialId = createOperation("Load Material", "Load material operation");
        String processId = createProcess("Circular Process");

        MvcResult laserCuttingResult = attachRoot(processId, laserCuttingId, 1);
        String laserCuttingNodeId = com.jayway.jsonpath.JsonPath.read(
                laserCuttingResult.getResponse().getContentAsString(),
                "$.operations[0].id"
        );
        MvcResult loadMaterialResult = attachChild(processId, laserCuttingNodeId, loadMaterialId, 1, "SEQUENTIAL");
        String loadMaterialNodeId = com.jayway.jsonpath.JsonPath.read(
                loadMaterialResult.getResponse().getContentAsString(),
                "$.operations[0].children[0].id"
        );

        expectChildRejected(
                processId,
                loadMaterialNodeId,
                laserCuttingId,
                1,
                "Circular dependency detected. Operation 'Laser Cutting' cannot be added as a child because it already exists in the ancestor chain."
        );
    }

    private String createOperation(String name, String description) throws Exception {
        String request = """
                {
                  "name": "%s",
                  "description": "%s"
                }
                """.formatted(name, description);

        MvcResult result = mockMvc.perform(post("/api/manufacturing/operations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(startsWith("op-")))
                .andReturn();

        return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }

    private String createProcess(String name) throws Exception {
        String request = """
                {
                  "name": "%s",
                  "description": "%s description",
                  "expectedTimeMs": 3600000
                }
                """.formatted(name, name);

        MvcResult result = mockMvc.perform(post("/api/manufacturing/processes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(startsWith("process-")))
                .andReturn();

        return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }

    private MvcResult attachRoot(String processId, String operationId, int sequenceNo) throws Exception {
        String request = """
                {
                  "operationId": "%s",
                  "sequence": %d,
                  "executionType": "SEQUENTIAL",
                  "dependencyType": "PREVIOUS"
                }
                """.formatted(operationId, sequenceNo);

        return mockMvc.perform(post("/api/manufacturing/processes/{processId}/operations", processId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andReturn();
    }

    private MvcResult attachChild(
            String processId,
            String parentProcessOperationId,
            String operationId,
            int sequenceNo,
            String executionType
    ) throws Exception {
        String request = """
                {
                  "parentId": "%s",
                  "childId": "%s",
                  "sequence": %d,
                  "executionType": "%s",
                  "dependencyType": "CHILD"
                }
                """.formatted(parentProcessOperationId, operationId, sequenceNo, executionType);

        return mockMvc.perform(post("/api/manufacturing/processes/{processId}/operations/children", processId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andReturn();
    }

    private void expectChildRejected(
            String processId,
            String parentProcessOperationId,
            String operationId,
            int sequenceNo,
            String message
    ) throws Exception {
        String request = """
                {
                  "parentId": "%s",
                  "childId": "%s",
                  "sequence": %d,
                  "executionType": "SEQUENTIAL",
                  "dependencyType": "CHILD"
                }
                """.formatted(parentProcessOperationId, operationId, sequenceNo);

        mockMvc.perform(post("/api/manufacturing/processes/{processId}/operations/children", processId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString(message)));
    }
}
