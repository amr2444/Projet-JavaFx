package com.pfm.baccalaureat.multiplayer.server;

import com.pfm.baccalaureat.model.entities.Category;
import com.pfm.baccalaureat.model.services.ScoreResult;
import com.pfm.baccalaureat.model.services.ScoreService;
import com.pfm.baccalaureat.multiplayer.protocol.ScoresMsg;
import com.pfm.baccalaureat.multiplayer.protocol.SubmitMsg;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

final class GameResultsBuilder {

    private GameResultsBuilder() {
    }

    static ScoresMsg build(List<Category> categories, Set<String> players, Map<String, SubmitMsg> submittedByPlayer, String letter) {
        ScoreService scoreService = new ScoreService();

        ScoresMsg msg = new ScoresMsg();
        Map<String, Map<Category, String>> inputsByPlayer = players.stream()
                .collect(Collectors.toMap(
                        player -> player,
                        player -> {
                            SubmitMsg sub = submittedByPlayer.get(player);

                            return categories.stream()
                                    .collect(Collectors.toMap(
                                            c -> c,
                                            c -> sub == null || sub.answersByCategoryId == null
                                                    ? ""
                                                    : sub.answersByCategoryId.getOrDefault(c.getId(), ""),
                                            (a, b) -> a,
                                            LinkedHashMap::new
                                    ));
                        },
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        Map<String, ScoreResult> resultsByPlayer = scoreService.computeMultiplayer(inputsByPlayer, letter);

        msg.submittedByPlayer = players.stream()
                .collect(Collectors.toMap(
                        player -> player,
                        submittedByPlayer::containsKey,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        msg.totalScoreByPlayer = resultsByPlayer.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().getTotalScore(),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        msg.detailScoreByPlayer = resultsByPlayer.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().getDetails().entrySet().stream()
                                .collect(Collectors.toMap(
                                        detail -> detail.getKey().getName(),
                                        Map.Entry::getValue,
                                        (a, b) -> a,
                                        LinkedHashMap::new
                                )),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        return msg;
    }
}
