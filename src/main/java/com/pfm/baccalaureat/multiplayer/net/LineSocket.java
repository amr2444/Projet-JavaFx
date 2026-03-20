package com.pfm.baccalaureat.multiplayer.net;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class LineSocket {
    private final Socket socket;
    private final BufferedReader in;
    private final BufferedWriter out;

    public LineSocket(Socket socket) throws IOException {
        this.socket = socket;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
    }

    public void sendLine(String line) throws IOException {
        out.write(line);
        out.write("\n");
        out.flush();
    }

    public String readLine() throws IOException {
        return in.readLine();
    }

    public void close() {
        try { socket.close(); } catch (IOException ignored) {}
    }
}
