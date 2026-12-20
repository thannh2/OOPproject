package src.assets;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

public final class AssetStore {
    private static final Map<String, BufferedImage> images = new HashMap<>();
    private AssetStore() {}

    public static URL url(String path) {
        URL resource = AssetStore.class.getResource(path);
        if (resource == null) throw new IllegalArgumentException("Thiếu tài nguyên " + path);
        return resource;
    }

    public static synchronized BufferedImage image(String path) {
        return images.computeIfAbsent(path, key -> {
            try {
                var decoded = ImageIO.read(url(key));
                if (decoded != null) return decoded;
            } catch (IOException e) {
                throw new IllegalStateException("Không đọc được " + key, e);
            }
            throw new IllegalStateException("Sai định dạng " + key);
        });
    }

    public static synchronized int decodedCount() { return images.size(); }
}
