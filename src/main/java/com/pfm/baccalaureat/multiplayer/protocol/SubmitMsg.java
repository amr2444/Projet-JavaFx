package com.pfm.baccalaureat.multiplayer.protocol;

import java.util.Map;

public class SubmitMsg extends Msg {
    public String nickname;
    public String letter;
    public Map<Integer, String> answersByCategoryId; // id -> word
    public SubmitMsg() { super("SUBMIT"); }
}
