package com.gregstanderfer.fafsa_edits_service.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end test of POST /v1/application through the real rule engine and
 * rule beans, verifying the { success, violations } contract.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String ADULT_APPLICATION = """
            {
              "studentInfo": {
                "firstName": "Jane",
                "lastName": "Smith",
                "ssn": "123456789",
                "dateOfBirth": "2003-05-15"
              },
              "dependencyStatus": "dependent",
              "maritalStatus": "single",
              "household": {"numberInHousehold": 4, "numberInCollege": 1},
              "income": {"studentIncome": 5000, "parentIncome": 65000},
              "stateOfResidence": "CA"
            }
            """;

    private static final String UNDERAGE_APPLICATION = """
            {
              "studentInfo": {
                "firstName": "John",
                "lastName": "Doe",
                "ssn": "123456789",
                "dateOfBirth": "2015-01-01"
              },
              "dependencyStatus": "dependent",
              "maritalStatus": "single",
              "household": {"numberInHousehold": 4, "numberInCollege": 1},
              "income": {"studentIncome": 0, "parentIncome": 65000},
              "stateOfResidence": "CA"
            }
            """;

    @Test
    void returnsSuccessForAdultStudent() throws Exception {
        mockMvc.perform(post("/v1/application")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ADULT_APPLICATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.violations").isEmpty());
    }

    @Test
    void returnsAgeViolationForUnderageStudent() throws Exception {
        mockMvc.perform(post("/v1/application")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UNDERAGE_APPLICATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.violations[0].ruleId").value("STUDENT_AGE"))
                .andExpect(jsonPath("$.violations[0].severity").value("ERROR"));
    }
}
