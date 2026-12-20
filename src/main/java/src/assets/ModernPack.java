package src.assets;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import java.util.function.Function;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

/** A missing or malformed optional pack must never prevent classic play. */
public final class ModernPack {
    private final Map<String,byte[]> files=new HashMap<>();
    private ModernPack() {}

    public static ModernPack load(String id) {
        if (!AssetCatalog.MODERN.contains(id)) return null;
        String root="/res/modern/"+id+"/";
        try {
            var lines=new String(read(root+"manifest.tsv"),StandardCharsets.UTF_8).lines().toList();
            if(lines.isEmpty() || !id.equals(lines.getFirst())) return null;
            return verify(id,lines.subList(1,lines.size()),name->read(root+name));
        } catch (IllegalArgumentException e) { return null; }
    }

    private static byte[] read(String path) {
        try(var in=ModernPack.class.getResourceAsStream(path)) {
            if(in!=null) return in.readAllBytes();
        } catch(IOException ignored) {}
        throw new IllegalArgumentException(path);
    }

    static ModernPack verify(String source,List<String> rows,Function<String,byte[]> read) {
        if(!source.matches("[a-z]+") || rows.isEmpty()) return null;
        ModernPack pack=new ModernPack();
        try {
            var sha=MessageDigest.getInstance("SHA-256");
            for(String row:rows) {
                if(!row.matches("[0-9a-f]{64}  [a-z0-9_-]+[.](png|wav|tsv)")) return null;
                String name=row.substring(66);
                byte[] bytes=read.apply(name);
                if(bytes==null || !row.startsWith(HexFormat.of().formatHex(sha.digest(bytes))) ||
                        pack.files.put(name,bytes)!=null) return null;
            }
            return pack;
        } catch(NoSuchAlgorithmException impossible) { throw new AssertionError(impossible); }
    }

    public InputStream open(String name) {
        if(!files.containsKey(name)) throw new IllegalArgumentException(name);
        return new ByteArrayInputStream(files.get(name));
    }
    public BufferedImage image(String name) {
        try(var in=open(name)) {
            var image=ImageIO.read(in);
            if(image!=null) return image;
        } catch(IOException ignored) {}
        throw new IllegalArgumentException(name);
    }
}
