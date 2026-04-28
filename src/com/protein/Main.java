package com.protein;

import com.protein.server.ProteinServer;

public class Main {
    public static void main(String[] args) throws Exception {
        new ProteinServer(8080).start();
    }
}