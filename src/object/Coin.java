package object;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import util.AssetPaths;

public class Coin {
    public int x, y;
    public int size = 28; // Slightly larger for premium high-detail rendering
    public boolean active = true;

    private static BufferedImage coinImage;
    private static boolean attemptedLoad = false;

    public Coin(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    private static void loadCoinImage() {
        if (attemptedLoad) return;
        attemptedLoad = true;
        try {
            File destFile = AssetPaths.resolve("assets/object/coin.png").toFile();
            
            // Auto copy from generated brain folder on first launch
            if (!destFile.exists()) {
                File sourceFile = new File("C:\\Users\\asus\\.gemini\\antigravity\\brain\\3fb5e2cd-9750-43fb-8c0f-e4da6df683e4\\gold_coin_sprite_1779195916297.png");
                if (sourceFile.exists()) {
                    destFile.getParentFile().mkdirs();
                    Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("[Coin] Generated coin sprite copied successfully!");
                }
            }
            
            if (destFile.exists()) {
                BufferedImage img = ImageIO.read(destFile);
                if (img != null) {
                    // Make black backdrop transparent
                    coinImage = makeColorTransparent(img, Color.BLACK, 40);
                    System.out.println("[Coin] Real coin sprite loaded successfully!");
                }
            }
        } catch (Exception e) {
            System.err.println("[Coin] Could not load coin sprite: " + e.getMessage() + ". Using premium vector fallback.");
        }
    }

    private static BufferedImage makeColorTransparent(BufferedImage img, Color target, int tolerance) {
        BufferedImage dimg = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = dimg.createGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();
        
        int tr = target.getRed();
        int tg = target.getGreen();
        int tb = target.getBlue();
        
        for (int y_ = 0; y_ < dimg.getHeight(); y_++) {
            for (int x_ = 0; x_ < dimg.getWidth(); x_++) {
                int rgb = dimg.getRGB(x_, y_);
                int r = (rgb >> 16) & 0xFF;
                int g_ = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                
                if (Math.abs(r - tr) <= tolerance &&
                    Math.abs(g_ - tg) <= tolerance &&
                    Math.abs(b - tb) <= tolerance) {
                    dimg.setRGB(x_, y_, 0); // Make transparent
                }
            }
        }
        return dimg;
    }

    public void draw(Graphics2D g2, int cameraX) {
        if (!active) return;
        int screenX = x - cameraX;
        
        loadCoinImage();
        
        if (coinImage != null) {
            // Draw premium real coin sprite
            g2.drawImage(coinImage, screenX, y, size, size, null);
        } else {
            // Premium Vector Fallback
            drawVectorCoin(g2, screenX, y, size);
        }
    }

    private void drawVectorCoin(Graphics2D g2, int sx, int sy, int s) {
        java.awt.RenderingHints oldHints = g2.getRenderingHints();
        g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Draw outer gold rim shadow (extruding to bottom-right for 3D depth)
        g2.setColor(new Color(180, 120, 0)); // Deep bronze gold
        g2.fillOval(sx + 1, sy + 2, s, s);

        // 2. Draw main shiny gold outer circle
        g2.setColor(new Color(255, 215, 0)); // Bright golden yellow
        g2.fillOval(sx, sy, s, s);

        // 3. Draw inner rim ridge (slightly darker inner circle)
        g2.setColor(new Color(225, 160, 5)); // Darker yellow-gold
        g2.fillOval(sx + 2, sy + 2, s - 4, s - 4);

        // 4. Draw center embossed coin core
        g2.setColor(new Color(255, 230, 80)); // Light warm gold
        g2.fillOval(sx + 4, sy + 4, s - 8, s - 8);

        // 5. Draw embossed letter "C" in center (stands for Coin / CyberMouse)
        g2.setColor(new Color(190, 130, 0)); // Shadow outline
        g2.drawString("C", sx + s/2 - 4 + 1, sy + s/2 + 5 + 1);
        g2.setColor(new Color(255, 255, 220)); // Raised highlight
        g2.drawString("C", sx + s/2 - 4, sy + s/2 + 5);

        // 6. Draw glowing diagonal light reflection/sheen
        g2.setColor(new Color(255, 255, 255, 100)); // Semi-transparent white shine
        g2.fillArc(sx + 2, sy + 2, s - 4, s - 4, 135, 90);
        
        g2.setRenderingHints(oldHints);
    }
    
    public Rectangle getBounds() {
        return new Rectangle(x, y, size, size);
    }
}
