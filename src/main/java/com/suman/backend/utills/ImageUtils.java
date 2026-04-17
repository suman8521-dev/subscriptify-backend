package com.suman.backend.utills;

import com.suman.backend.exception.ApplicationException;
import com.suman.backend.utills.profileimageprocess.PhotoDimension;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for handling user profile image operations such as resizing, circular masking,
 * avatar generation, and saving images to disk or S3.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ImageUtils {

    //private final S3CrudUtil s3CrudUtil;

    /** Predefined color palette for avatar backgrounds */
    private static final Map<Integer, Color> COLORS_MAP =
            Map.ofEntries(
                    Map.entry(1, new Color(255, 87, 34)),
                    Map.entry(2, new Color(76, 175, 80)),
                    Map.entry(3, new Color(33, 150, 243)),
                    Map.entry(4, new Color(156, 39, 176)),
                    Map.entry(5, new Color(0, 150, 136)),
                    Map.entry(6, new Color(255, 193, 7)),
                    Map.entry(7, new Color(63, 81, 181)),
                    Map.entry(8, new Color(139, 195, 74)),
                    Map.entry(9, new Color(233, 30, 99)),
                    Map.entry(10, new Color(0, 188, 212)),
                    Map.entry(11, new Color(121, 85, 72)),
                    Map.entry(12, new Color(255, 152, 0)),
                    Map.entry(13, new Color(96, 125, 139)),
                    Map.entry(14, new Color(158, 158, 158)),
                    Map.entry(15, new Color(205, 220, 57)),
                    Map.entry(16, new Color(103, 58, 183)),
                    Map.entry(17, new Color(3, 169, 244)),
                    Map.entry(18, new Color(244, 67, 54)),
                    Map.entry(19, new Color(0, 150, 136)),
                    Map.entry(20, new Color(255, 87, 34)),
                    Map.entry(21, new Color(76, 175, 80)),
                    Map.entry(22, new Color(33, 150, 243)),
                    Map.entry(23, new Color(156, 39, 176)),
                    Map.entry(24, new Color(0, 188, 212)),
                    Map.entry(25, new Color(255, 152, 0)),
                    Map.entry(26, new Color(96, 125, 159)));

    /** Generates resized variants for all {@link PhotoDimension} values. */
    public Map<PhotoDimension, BufferedImage> generateAllVariationsForImage(BufferedImage image)
            throws IOException {
        if (image == null) throw new ApplicationException("Image must not be null or empty");

        Map<PhotoDimension, BufferedImage> result = new HashMap<>();
        for (PhotoDimension dim : PhotoDimension.values()) {
            result.put(dim, resizeImage(image, dim, true));
        }
        return result;
    }

    /** Resize image with or without aspect ratio. */
    public BufferedImage resizeImage(
            BufferedImage original, PhotoDimension dimension, boolean keepAspect)
            throws IOException {
        return keepAspect
                ? resizeImageWithAspectRatio(original, dimension)
                : resizeImageStretched(original, dimension);
    }

    /** Resize image by stretching to fit (no aspect ratio). */
    private BufferedImage resizeImageStretched(BufferedImage original, PhotoDimension dimension) {
        BufferedImage resized =
                new BufferedImage(
                        dimension.getWidth(), dimension.getLength(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = resized.createGraphics();
        applyQualityRenderingHints(g2);
        g2.drawImage(original, 0, 0, dimension.getWidth(), dimension.getLength(), null);
        g2.dispose();
        return resized;
    }

    /** Resize image preserving aspect ratio, centered on background. */
    public BufferedImage resizeImageWithAspectRatio(
            BufferedImage original, PhotoDimension dimension) {
        int targetW = dimension.getWidth();
        int targetH = dimension.getLength();
        double scale =
                Math.min(
                        (double) targetW / original.getWidth(),
                        (double) targetH / original.getHeight());
        int newW = (int) (original.getWidth() * scale);
        int newH = (int) (original.getHeight() * scale);

        BufferedImage resized = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = resized.createGraphics();
        applyQualityRenderingHints(g2);

        // Background
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, targetW, targetH);

        int x = (targetW - newW) / 2;
        int y = (targetH - newH) / 2;
        g2.drawImage(original, x, y, newW, newH, null);
        g2.dispose();

        return resized;
    }

    /** Makes a BufferedImage perfectly circular (fixes height/width mismatch issue). */
    /**
     * Converts any image to a perfectly circular one, cropped to a square before applying the
     * circular mask — no white borders.
     */
    public static BufferedImage makeImageCircular(BufferedImage source) {
        // Crop to centered square
        int size = Math.min(source.getWidth(), source.getHeight());
        int x = (source.getWidth() - size) / 2;
        int y = (source.getHeight() - size) / 2;

        // Properly crop centered square
        BufferedImage square = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = square.createGraphics();
        g.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(source, 0, 0, size, size, x, y, x + size, y + size, null);
        g.dispose();

        // Draw circular mask
        BufferedImage circular = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = circular.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        Ellipse2D.Double circle = new Ellipse2D.Double(0, 0, size, size);
        g2.setClip(circle);
        g2.drawImage(square, 0, 0, null);
        g2.dispose();

        return circular;
    }

    /** Quality rendering hints */
    private void applyQualityRenderingHints(Graphics2D g2) {
        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    }

    /** Generates avatar with gradient background and user initial. */
    public BufferedImage generateImages(String text, PhotoDimension dim, boolean circular) {
        int width = dim.getWidth();
        int height = dim.getLength();

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        applyQualityRenderingHints(g2);

        // Background gradient
        Color base = COLORS_MAP.get(getRandomNumber(1, 26));
        GradientPaint gp = new GradientPaint(0, 0, base.brighter(), width, height, base.darker());
        g2.setPaint(gp);
        g2.fillRect(0, 0, width, height);

        // Text
        g2.setFont(new Font("SansSerif", Font.BOLD, (int) (width * 0.45)));
        g2.setColor(Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        int x = (width - fm.stringWidth(text)) / 2;
        int y = (height - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, x, y);

        g2.dispose();
        return circular ? makeImageCircular(image) : image;
    }

//    /** Save BufferedImage to S3 as PNG. */
//    @SneakyThrows
//    public void saveImageToS3(BufferedImage image, String bucket, String key) {
//        if (image == null) throw new IllegalArgumentException("Image cannot be null");
//        if (bucket == null || bucket.isBlank())
//            throw new IllegalArgumentException("Bucket name required");
//        if (key == null || key.isBlank()) throw new IllegalArgumentException("S3 key required");
//
//        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
//            ImageIO.write(image, "png", baos);
//            s3CrudUtil.putBytes(bucket, key, baos.toByteArray(), "image/png", null);
//            log.info("Image uploaded to S3: {}/{}", bucket, key);
//        }
//    }

    /**
     * generate a random number between min and max inclusive
     *
     * @param min
     * @param max
     * @return
     */
    public static int getRandomNumber(int min, int max) {
        int range = max - min + 1;
        return (int) (Math.random() * range) + min;
    }
}