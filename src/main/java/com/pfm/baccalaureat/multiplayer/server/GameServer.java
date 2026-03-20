package com.pfm.baccalaureat.multiplayer.server;

import com.google.gson.Gson;
import com.pfm.baccalaureat.model.dao.CategoryDAO;
import com.pfm.baccalaureat.model.dao.SQLiteCategoryDAO;
import com.pfm.baccalaureat.model.entities.Category;
import com.pfm.baccalaureat.model.services.ScoreResult;
import com.pfm.baccalaureat.model.services.ScoreService;
import com.pfm.baccalaureat.multiplayer.net.LineSocket;
import com.pfm.baccalaureat.multiplayer.protocol.*;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class GameServer {

    private final Gson gson = new Gson();

    private final int port;
    private final int timeoutSec;

    private final CategoryDAO categoryDAO = new SQLiteCategoryDAO();
    private final List<Category> categories = new CopyOnWriteArrayList<>();

    private volatile String letter;

    private final Map<String, SubmitMsg> submissions = new ConcurrentHashMap<>();
    private final Set<String> connectedPlayers = ConcurrentHashMap.newKeySet();
    private final List<ClientHandler> clients = new CopyOnWriteArrayList<>();

    // ✅ THREADS “propres” via pool
    private final ExecutorService pool = Executors.newCachedThreadPool();

    // Pour arrêter accept() proprement
    private volatile boolean running = true;

    public GameServer(int port, int timeoutSec) {
        this.port = port;
        this.timeoutSec = timeoutSec;
    }

    public void start() throws IOException {
        // charge catégories
        categories.clear();
        categories.addAll(categoryDAO.getAll());
        if (categories.isEmpty()) throw new IllegalStateException("Aucune catégorie dans la DB.");

        letter = randomLetter();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("SERVER started on port " + port);
            System.out.println("Round started: letter=" + letter + " duration=" + timeoutSec + "s");

            // ✅ Thread accept (via pool)
            Future<?> acceptTask = pool.submit(() -> acceptLoop(serverSocket));

            // ✅ Thread timer séparé (via pool)
            pool.submit(() -> {
                try {
                    Thread.sleep(timeoutSec * 1000L);
                } catch (InterruptedException ignored) {}

                ScoresMsg scores = computeScores();
                broadcast(scores);

                System.out.println("Scores sent. Game finished.");
                stop(serverSocket, acceptTask);
            });

            // On attend que le serveur se termine
            while (running) {
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
            }
        } finally {
            shutdownPool();
        }
    }

    private void acceptLoop(ServerSocket serverSocket) {
        while (running) {
            try {
                Socket socket = serverSocket.accept();
                ClientHandler ch = new ClientHandler(socket);
                clients.add(ch);

                // ✅ un thread par client, géré par pool
                pool.submit(ch);

            } catch (IOException e) {
                if (running) System.out.println("Accept stopped: " + e.getMessage());
                break;
            }
        }
    }

    private void stop(ServerSocket serverSocket, Future<?> acceptTask) {
        running = false;

        try { serverSocket.close(); } catch (Exception ignored) {}

        if (acceptTask != null) acceptTask.cancel(true);

        // ferme sockets clients
        clients.forEach(ClientHandler::closeQuietly);

        shutdownPool();
    }

    private void shutdownPool() {
        pool.shutdown();
        try {
            if (!pool.awaitTermination(2, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
        }
    }

    // ✅ STREAMS: calcul scores avec stream + toMap
    private ScoresMsg computeScores() {
        return buildScoresMsg(connectedPlayers, submissions);
    }

    ScoresMsg buildScoresMsg(Set<String> players, Map<String, SubmitMsg> submittedByPlayer) {
        return GameResultsBuilder.build(categories, players, submittedByPlayer, letter);
    }

    private void broadcast(Object anyMsg) {
        String json = gson.toJson(anyMsg);
        clients.forEach(ch -> {
            try { ch.send(json); } catch (Exception ignored) {}
        });
    }

    private String randomLetter() {
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        return String.valueOf(letters.charAt(new Random().nextInt(letters.length())));
    }

    private class ClientHandler implements Runnable {
        private final LineSocket sock;
        private String nickname = "player";

        ClientHandler(Socket socket) throws IOException {
            this.sock = new LineSocket(socket);
        }

        void send(String json) throws IOException { sock.sendLine(json); }

        void closeQuietly() {
            try { sock.close(); } catch (Exception ignored) {}
        }

        @Override
        public void run() {
            try {
                // attend JOIN
                String line = sock.readLine();
                JoinMsg join = gson.fromJson(line, JoinMsg.class);
                if (join != null && "JOIN".equals(join.type)) nickname = join.nickname;
                connectedPlayers.add(nickname);

                // ✅ STREAM: mapping categories => DTO
                StateMsg state = new StateMsg();
                state.letter = letter;
                state.timeoutSec = timeoutSec;
                state.categories = categories.stream()
                        .map(c -> new CategoryDTO(c.getId(), c.getName()))
                        .toList();

                send(gson.toJson(state));

                // lit messages
                while ((line = sock.readLine()) != null) {
                    Msg base = gson.fromJson(line, Msg.class);
                    if (base == null) continue;

                    if ("SUBMIT".equals(base.type)) {
                        SubmitMsg sub = gson.fromJson(line, SubmitMsg.class);
                        if (sub != null) submissions.put(nickname, sub);
                    }
                }

            } catch (Exception ignored) {
                // client disconnected
            } finally {
                if (running) {
                    connectedPlayers.remove(nickname);
                    submissions.remove(nickname);
                }
                closeQuietly();
            }
        }
    }
}
