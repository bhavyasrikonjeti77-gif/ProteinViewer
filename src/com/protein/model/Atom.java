package com.protein.model;

public class Atom {
    private final double x, y, z;
    private final String chainId;

    public Atom(double x, double y, double z, String chainId) {
        this.x = x; this.y = y; this.z = z;
        this.chainId = chainId;
    }

    public double getX()       { return x; }
    public double getY()       { return y; }
    public double getZ()       { return z; }
    public String getChainId() { return chainId; }
}