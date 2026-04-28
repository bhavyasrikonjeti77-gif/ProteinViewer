package com.protein.server;

import com.protein.api.PdbApiClient;
import com.protein.model.Atom;
import com.protein.parser.PdbParser;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.util.List;

public class ProteinServer {
    private final int port;
    private final PdbApiClient apiClient = new PdbApiClient();
    private final PdbParser parser = new PdbParser();

    public ProteinServer(int port) {
        this.port = port;
    }

    public void start() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Serve index.html
        server.createContext("/", exchange -> {
            byte[] bytes = Files.readAllBytes(
    new File(System.getProperty("user.dir") + "/src/com/protein/index.html").toPath()
);

            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);

            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        });

        // API endpoint
        server.createContext("/api/protein", exchange -> {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Content-Type", "application/json");

            String query = exchange.getRequestURI().getQuery();
            String pdbId = (query != null && query.startsWith("id=")) ? query.substring(3) : "";

            try {
                String raw = apiClient.fetchPdb(pdbId);
                List<Atom> atoms = parser.parse(raw);

                byte[] body = buildJson(atoms, pdbId).getBytes();
                exchange.sendResponseHeaders(200, body.length);

                OutputStream os = exchange.getResponseBody();
                os.write(body);
                os.close();

            } catch (Exception e) {
                byte[] err = ("{\"error\":\"" + e.getMessage() + "\"}").getBytes();
                exchange.sendResponseHeaders(500, err.length);

                OutputStream os = exchange.getResponseBody();
                os.write(err);
                os.close();
            }
        });

        server.start();
        System.out.println("Server started at http://localhost:" + port);
    }

    private String buildJson(List<Atom> atoms, String pdbId) {
        StringBuilder sb = new StringBuilder();

        sb.append("{\"pdbId\":\"").append(pdbId.toUpperCase()).append("\",");
        sb.append("\"count\":").append(atoms.size()).append(",\"atoms\":[");

        for (int i = 0; i < atoms.size(); i++) {
            Atom a = atoms.get(i);

            sb.append("{\"x\":").append(a.getX())
              .append(",\"y\":").append(a.getY())
              .append(",\"z\":").append(a.getZ())
              .append(",\"c\":\"").append(a.getChainId()).append("\"}");

            if (i < atoms.size() - 1) sb.append(",");
        }

        sb.append("]}");
        return sb.toString();
    }
}