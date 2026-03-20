package com.pfm.baccalaureat;

import com.pfm.baccalaureat.model.dao.SQLiteWordDAO;
import com.pfm.baccalaureat.model.entities.Category;
import com.pfm.baccalaureat.model.services.ValidationOutcome;
import com.pfm.baccalaureat.model.services.ValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidationServiceTest {

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseSupport.prepareIsolatedDatabase();
    }

    @Test
    void rejecteUnMotQuandLaLettreNeCorrespondPas() throws Exception {
        Category country = TestDatabaseSupport.createCategory("Pays");

        ValidationOutcome outcome = new ValidationService().validate("Maroc", "B", country);

        assertFalse(outcome.isValid());
        assertTrue(outcome.getReason().contains("Ne commence pas par 'B'"));
    }

    @Test
    void accepteUnMotDepuisLeCacheLocalSansApi() throws Exception {
        Category country = TestDatabaseSupport.createCategory("Pays");
        new SQLiteWordDAO().insert("maroc", "m", country.getId());

        ValidationOutcome outcome = new ValidationService().validate("Maroc", "M", country);

        assertTrue(outcome.isValid());
        assertTrue(outcome.getReason().contains("cache local"));
    }

    @Test
    void accepteUnPaysEnModeRelaxSansAppelWeb() throws Exception {
        Category country = TestDatabaseSupport.createCategory("Pays");

        ValidationOutcome outcome = new ValidationService().validate("Maroc", "M", country);

        assertTrue(outcome.isValid());
        assertFalse(outcome.isVerifiedByApi());
        assertTrue(outcome.getReason().contains("RELAX"));
    }
}
