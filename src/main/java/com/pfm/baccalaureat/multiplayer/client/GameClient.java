package com.pfm.baccalaureat.multiplayer.client;

import com.google.gson.Gson;
import com.pfm.baccalaureat.multiplayer.net.LineSocket;
import com.pfm.baccalaureat.multiplayer.protocol.*;

import java.io.IOException;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class GameClient {

    private final Gson gson = new Gson();
    private LineSocket sock;

    // Connexion + réception de l'état
    public StateMsg connect(String host, int port, String nickname) throws IOException {
        sock = new LineSocket(new Socket(host, port));

        JoinMsg join = new JoinMsg();
        join.type = "JOIN";
        join.nickname = nickname;

        sock.sendLine(gson.toJson(join));

        String stateLine = sock.readLine();
        return gson.fromJson(stateLine, StateMsg.class);
    }

    // Envoi des réponses
    public void submit(String nickname, String letter, Map<Integer, String> answersByCategoryId) throws IOException {
        SubmitMsg sub = new SubmitMsg();
        sub.type = "SUBMIT";
        sub.nickname = nickname;
        sub.letter = letter;

        // STREAMS ✅ (copie propre)
        sub.answersByCategoryId = answersByCategoryId.entrySet()
                .stream()
                .collect(HashMap::new,
                        (m, e) -> m.put(e.getKey(), e.getValue()),
                        HashMap::putAll);

        sock.sendLine(gson.toJson(sub));
    }

    // THREAD ✅ : écoute non bloquante
    public void listenScores(Consumer<ScoresMsg> onScores) {
        Thread t = new Thread(() -> {
            try {
                ScoresMsg s = waitScores();
                if (s != null) onScores.accept(s);
            } catch (Exception ignored) {}
        }, "scores-listener");
        t.setDaemon(true);
        t.start();
    }


    private ScoresMsg waitScores() throws IOException {
        if (sock == null) {
            return null;
        }
        
        String line = sock.readLine();
        if (line == null || line.isBlank()) {
            return null;
        }
        
        return gson.fromJson(line, ScoresMsg.class);
    }


    public void close() {
        if (sock != null) sock.close();
    }
}
