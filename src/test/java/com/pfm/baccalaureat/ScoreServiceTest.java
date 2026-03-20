package com.pfm.baccalaureat;

import com.pfm.baccalaureat.model.entities.Category;
import com.pfm.baccalaureat.model.services.ScoreResult;
import com.pfm.baccalaureat.model.services.ScoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScoreServiceTest {

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseSupport.prepareIsolatedDatabase();
    }

    @Test
    void calculeLeScoreAvecUnMotValideEtUnChampVide() throws Exception {
        Category country = TestDatabaseSupport.createCategory("Pays");
        Category generic = TestDatabaseSupport.createCategory("Fruit");

        Map<Category, String> inputs = new LinkedHashMap<>();
        inputs.put(country, "Maroc");
        inputs.put(generic, "");

        ScoreResult result = new ScoreService().compute(inputs, "M");

        assertEquals(10, result.getTotalScore());
        assertEquals(10, result.getDetails().get(country));
        assertEquals(0, result.getDetails().get(generic));
    }

    @Test
    void utiliseLaConfigurationPourLeScoreValideEtUnique() throws Exception {
        TestDatabaseSupport.setConfigValue("score.valid", "7");
        TestDatabaseSupport.setConfigValue("score.unique", "13");

        Category country = TestDatabaseSupport.createCategory("Pays");
        Category city = TestDatabaseSupport.createCategory("Ville");

        Map<Category, String> soloInputs = new LinkedHashMap<>();
        soloInputs.put(country, "Maroc");

        ScoreResult soloResult = new ScoreService().compute(soloInputs, "M");

        Map<String, Map<Category, String>> multiInputs = new LinkedHashMap<>();
        Map<Category, String> aliceInputs = new LinkedHashMap<>();
        aliceInputs.put(country, "Maroc");
        aliceInputs.put(city, "Marrakech");
        multiInputs.put("Alice", aliceInputs);

        Map<Category, String> bobInputs = new LinkedHashMap<>();
        bobInputs.put(country, "Maroc");
        bobInputs.put(city, "Meknes");
        multiInputs.put("Bob", bobInputs);

        Map<String, ScoreResult> multiResults = new ScoreService().computeMultiplayer(multiInputs, "M");

        assertEquals(7, soloResult.getTotalScore());
        assertEquals(7, soloResult.getDetails().get(country));
        assertEquals(20, multiResults.get("Alice").getTotalScore());
        assertEquals(7, multiResults.get("Alice").getDetails().get(country));
        assertEquals(13, multiResults.get("Alice").getDetails().get(city));
    }

    @Test
    void donneZeroQuandLeMotEstInvalide() throws Exception {
        Category country = TestDatabaseSupport.createCategory("Pays");

        Map<Category, String> inputs = new LinkedHashMap<>();
        inputs.put(country, "123");

        ScoreResult result = new ScoreService().compute(inputs, "M");

        assertEquals(0, result.getTotalScore());
        assertEquals(0, result.getDetails().get(country));
    }

    @Test
    void attribueLeBonusUniqueSeulementAuxMotsNonPartages() throws Exception {
        Category country = TestDatabaseSupport.createCategory("Pays");
        Category city = TestDatabaseSupport.createCategory("Ville");

        Map<String, Map<Category, String>> inputsByPlayer = new LinkedHashMap<>();

        Map<Category, String> aliceInputs = new LinkedHashMap<>();
        aliceInputs.put(country, "Maroc");
        aliceInputs.put(city, "Marrakech");
        inputsByPlayer.put("Alice", aliceInputs);

        Map<Category, String> bobInputs = new LinkedHashMap<>();
        bobInputs.put(country, "Maroc");
        bobInputs.put(city, "Meknes");
        inputsByPlayer.put("Bob", bobInputs);

        Map<String, ScoreResult> results = new ScoreService().computeMultiplayer(inputsByPlayer, "M");

        assertEquals(30, results.get("Alice").getTotalScore());
        assertEquals(10, results.get("Alice").getDetails().get(country));
        assertEquals(20, results.get("Alice").getDetails().get(city));

        assertEquals(30, results.get("Bob").getTotalScore());
        assertEquals(10, results.get("Bob").getDetails().get(country));
        assertEquals(20, results.get("Bob").getDetails().get(city));
    }
}
