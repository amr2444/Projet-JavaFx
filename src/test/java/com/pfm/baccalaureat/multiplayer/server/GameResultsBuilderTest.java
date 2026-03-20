package com.pfm.baccalaureat.multiplayer.server;

import com.pfm.baccalaureat.TestDatabaseSupport;
import com.pfm.baccalaureat.model.entities.Category;
import com.pfm.baccalaureat.multiplayer.protocol.ScoresMsg;
import com.pfm.baccalaureat.multiplayer.protocol.SubmitMsg;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameResultsBuilderTest {

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseSupport.prepareIsolatedDatabase();
    }

    @Test
    void inclutLesJoueursSansSoumissionDansLesResultats() throws Exception {
        Category country = TestDatabaseSupport.createCategory("Pays");

        Set<String> players = new LinkedHashSet<>();
        players.add("Alice");
        players.add("Bob");

        SubmitMsg aliceSubmit = new SubmitMsg();
        aliceSubmit.answersByCategoryId = new LinkedHashMap<>();
        aliceSubmit.answersByCategoryId.put(country.getId(), "Maroc");

        Map<String, SubmitMsg> submissions = new LinkedHashMap<>();
        submissions.put("Alice", aliceSubmit);

        ScoresMsg scores = GameResultsBuilder.build(List.of(country), players, submissions, "M");

        assertEquals(20, scores.totalScoreByPlayer.get("Alice"));
        assertEquals(0, scores.totalScoreByPlayer.get("Bob"));
        assertTrue(scores.submittedByPlayer.get("Alice"));
        assertFalse(scores.submittedByPlayer.get("Bob"));
        assertEquals(0, scores.detailScoreByPlayer.get("Bob").get("Pays"));
    }
}
