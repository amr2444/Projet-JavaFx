package com.pfm.baccalaureat.multiplayer.protocol;

import java.util.Map;

public class ScoresMsg extends Msg {
    public Map<String, Integer> totalScoreByPlayer; // nickname -> score
    public Map<String, Map<String, Integer>> detailScoreByPlayer; // nickname -> category -> score
    public Map<String, Boolean> submittedByPlayer; // nickname -> submitted at least once
    public ScoresMsg() { super("SCORES"); }
}
