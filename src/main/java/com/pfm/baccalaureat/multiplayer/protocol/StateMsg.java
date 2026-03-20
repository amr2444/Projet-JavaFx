package com.pfm.baccalaureat.multiplayer.protocol;

import java.util.List;

public class StateMsg extends Msg {
    public String letter;
    public int timeoutSec;
    public List<CategoryDTO> categories;

    public StateMsg() { super("STATE"); }
}
