package com.pfm.baccalaureat.multiplayer.protocol;

public class JoinMsg extends Msg {
    public String nickname;
    public JoinMsg() { super("JOIN"); }
}
