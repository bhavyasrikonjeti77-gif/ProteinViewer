package com.protein.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class PdbApiClient {
    private final HttpClient client = HttpClient.newHttpClient();

    public String fetchPdb(String pdbId) throws Exception {
        String url = "https://files.rcsb.org/download/" + pdbId.toUpperCase() + ".pdb";
        System.out.println("[API] Fetching: " + url);
        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(url)).GET().build();
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) throw new Exception("PDB ID not found: " + pdbId);
        return res.body();
    }
}