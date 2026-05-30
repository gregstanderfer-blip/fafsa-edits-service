package com.gregstanderfer.fafsa_edits_service.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies the POST /v1/application endpoint accepts the documented payload
 * shape and returns the { success, violations } contract.
 */
@WebMvcTest(ApplicationController.class)
class ApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String VALID_APPLICATION = """
            {
              "studentInfo": {
                "firstName": "Jane",
                "lastName": "Smith",
                "ssn": "123456789",
                "dateOfBirth": "2003-05-15"
              },
              "dependencyStatus": "dependent",
              "maritalStatus": "single",
              "household": {
                "numberInHousehold": 4,
                "numberInCollege": 1
              },
              "income": {
                "studentIncome": 5000,
                "parentIncome": 65000
              },
              "stateOfResidence": "CA"
            }
            """;

    @Test
    void acceptsApplicationAndReturnsValidationResult() throws Exception {
        mockMvc.perform(post("/v1/application")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_APPLICATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.violations").isArray());
    }
}
