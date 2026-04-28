package com.protein.parser;

import com.protein.model.Atom;
import java.util.ArrayList;
import java.util.List;

public class PdbParser {
    public List<Atom> parse(String rawPdb) {
        List<Atom> atoms = new ArrayList<>();
        for (String line : rawPdb.split("\n")) {
            if (!line.startsWith("ATOM") && !line.startsWith("HETATM")) continue;
            if (line.length() < 54) continue;
            try {
                String chainId = line.substring(21, 22).trim();
                double x = Double.parseDouble(line.substring(30, 38).trim());
                double y = Double.parseDouble(line.substring(38, 46).trim());
                double z = Double.parseDouble(line.substring(46, 54).trim());
                atoms.add(new Atom(x, y, z, chainId));
            } catch (NumberFormatException ignored) {}
        }
        System.out.println("[Parser] Found " + atoms.size() + " atoms");
        return atoms;
    }
}
