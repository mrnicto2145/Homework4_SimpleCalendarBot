package com.simplecalendarbot.simplebot.game.secret;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Рисует текст цветом, почти совпадающим с фоном. Видно после «Яркость/Уровни» в редакторе.
 */
public class HiddenTextPainter {

    static final int MIN_SIDE = 400;
    static final int MAX_SIDE = 1600;

    private final int colorDelta;

    /**
     * @param colorDelta насколько цвет текста отличается от фона (по каждому каналу)
     */
    public HiddenTextPainter(int colorDelta) {
        this.colorDelta = colorDelta;
    }

    /**
     * @return PNG с нарисованным текстом
     */
    public byte[] paint(BufferedImage source, String text) {
        BufferedImage image = normalize(source);
        Graphics2D g = image.createGraphics();
        // без сглаживания: иначе края букв дадут промежуточные, более заметные цвета
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);

        int fontSize = Math.max(24, image.getWidth() / 8);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
        FontMetrics metrics = g.getFontMetrics();
        int maxWidth = image.getWidth() * 9 / 10;
        if (metrics.stringWidth(text) > maxWidth) {
            fontSize = fontSize * maxWidth / metrics.stringWidth(text);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
            metrics = g.getFontMetrics();
        }

        int width = metrics.stringWidth(text);
        int x = (image.getWidth() - width) / 2;
        int top = (image.getHeight() - metrics.getHeight()) / 2;
        Color background = averageColor(image, x, top, width, metrics.getHeight());
        g.setColor(shift(background));
        g.drawString(text, x, top + metrics.getAscent());
        g.dispose();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, "png", out);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out.toByteArray();
    }

    /** RGB-копия разумного размера: огромные фото уменьшаются, крошечные — увеличиваются. */
    private static BufferedImage normalize(BufferedImage source) {
        int side = Math.max(source.getWidth(), source.getHeight());
        double scale = 1.0;
        if (side > MAX_SIDE) {
            scale = (double) MAX_SIDE / side;
        } else if (side < MIN_SIDE) {
            scale = (double) MIN_SIDE / side;
        }
        int w = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int h = Math.max(1, (int) Math.round(source.getHeight() * scale));
        BufferedImage copy = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = copy.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(source, 0, 0, w, h, null);
        g.dispose();
        return copy;
    }

    private static Color averageColor(BufferedImage image, int x, int y, int w, int h) {
        int x0 = Math.max(0, x);
        int y0 = Math.max(0, y);
        int x1 = Math.min(image.getWidth(), x + w);
        int y1 = Math.min(image.getHeight(), y + h);
        long r = 0;
        long gr = 0;
        long b = 0;
        long count = 0;
        for (int py = y0; py < y1; py++) {
            for (int px = x0; px < x1; px++) {
                int rgb = image.getRGB(px, py);
                r += (rgb >> 16) & 0xFF;
                gr += (rgb >> 8) & 0xFF;
                b += rgb & 0xFF;
                count++;
            }
        }
        if (count == 0) {
            return Color.GRAY;
        }
        return new Color((int) (r / count), (int) (gr / count), (int) (b / count));
    }

    /** На светлом фоне — чуть темнее, на тёмном — чуть светлее. */
    private Color shift(Color color) {
        int brightness = (color.getRed() + color.getGreen() + color.getBlue()) / 3;
        int delta = brightness > 127 ? -colorDelta : colorDelta;
        return new Color(clamp(color.getRed() + delta),
                clamp(color.getGreen() + delta),
                clamp(color.getBlue() + delta));
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
