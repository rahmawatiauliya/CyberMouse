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

public class Cheese {
    public int x, y;
    public int width = 36;   // Made slightly larger for better detail
    public int height = 26;  // Made slightly larger for better detail
    public boolean active = true;

    private static BufferedImage cheeseImage;
    private static boolean attemptedLoad = false;

    public Cheese(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    private static void loadCheeseImage() {
        if (attemptedLoad) return;
        attemptedLoad = true;
        try {
            // Path to where we want the sprite to reside in the game assets
            File destFile = AssetPaths.resolve("assets/object/cheese.png").toFile();
            
            // Check if it already exists. If not, try to copy it from the generated image location
            if (!destFile.exists()) {
                File sourceFile = new File("C:\\Users\\asus\\.gemini\\antigravity\\brain\\3fb5e2cd-9750-43fb-8c0f-e4da6df683e4\\cheese_sprite_1779193869892.png");
                if (sourceFile.exists()) {
                    destFile.getParentFile().mkdirs();
                    Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("[Cheese] Generated cheese sprite copied to assets/object/cheese.png successfully!");
                }
            }
            
            // Load the image if it exists now
            if (destFile.exists()) {
                BufferedImage img = ImageIO.read(destFile);
                if (img != null) {
                    // Make the black background transparent with a clean tolerance
                    cheeseImage = makeColorTransparent(img, Color.BLACK, 40);
                    System.out.println("[Cheese] Real cheese sprite loaded successfully!");
                }
            }
        } catch (Exception e) {
            System.err.println("[Cheese] Could not load real cheese sprite: " + e.getMessage() + ". Using premium vector fallback.");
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
        
        loadCheeseImage();
        
        if (cheeseImage != null) {
            // Draw the premium real cheese sprite
            g2.drawImage(cheeseImage, screenX, y, width, height, null);
        } else {
            // Premium Vector Fallback
            drawVectorCheese(g2, screenX, y, width, height);
        }
    }

    private void drawVectorCheese(Graphics2D g2, int sx, int sy, int w, int h) {
        java.awt.RenderingHints oldHints = g2.getRenderingHints();
        g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);

        // Premium Color Palette
        Color topColor = new Color(255, 230, 80);      // Bright sunny yellow
        Color sideColor = new Color(255, 190, 30);     // Warm golden yellow
        Color crustColor = new Color(235, 110, 20);    // Warm orange crust
        Color holeColor = new Color(210, 150, 10);     // Shadow for inside holes
        Color holeShadow = new Color(180, 120, 0);     // Deeper edge shadow inside holes

        int crustW = (int) (w * 0.18);
        int wedgeW = w - crustW;
        
        // 1. Draw orange-brown back crust
        g2.setColor(crustColor);
        g2.fillRoundRect(sx + wedgeW - 2, sy + 2, crustW + 2, h - 4, 8, 8);

        // 2. Draw side face (bottom-right 3D extrusion of the wedge)
        int[] sideX = { sx, sx + wedgeW, sx + wedgeW, sx };
        int[] sideY = { sy + h / 2, sy + h / 2, sy + h - 2, sy + h / 2 + 5 };
        g2.setColor(sideColor);
        g2.fillPolygon(sideX, sideY, 4);

        // 3. Draw top surface (top angled face)
        int[] topX = { sx, sx + (int)(wedgeW * 0.8), sx + wedgeW };
        int[] topY = { sy + h / 2, sy + 2, sy + h / 2 };
        g2.setColor(topColor);
        g2.fillPolygon(topX, topY, 3);

        // 4. Draw cartoon holes on top and side to look real
        // Hole 1 (Top surface)
        g2.setColor(holeShadow);
        g2.fillOval(sx + (int)(wedgeW * 0.5), sy + (int)(h * 0.22), 6, 4);
        g2.setColor(holeColor);
        g2.fillOval(sx + (int)(wedgeW * 0.5), sy + (int)(h * 0.24), 6, 3);

        // Hole 2 (Side surface - left)
        g2.setColor(holeShadow);
        g2.fillOval(sx + (int)(wedgeW * 0.25), sy + (int)(h * 0.62), 5, 5);
        g2.setColor(holeColor);
        g2.fillOval(sx + (int)(wedgeW * 0.25), sy + (int)(h * 0.64), 5, 4);

        // Hole 3 (Side surface - right)
        g2.setColor(holeShadow);
        g2.fillOval(sx + (int)(wedgeW * 0.65), sy + (int)(h * 0.55), 7, 6);
        g2.setColor(holeColor);
        g2.fillOval(sx + (int)(wedgeW * 0.65), sy + (int)(h * 0.57), 7, 5);
        
        g2.setRenderingHints(oldHints);
    }
    
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }
}
