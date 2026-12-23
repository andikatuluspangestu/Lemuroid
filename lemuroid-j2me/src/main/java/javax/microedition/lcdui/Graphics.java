package javax.microedition.lcdui;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

public class Graphics {
    public static final int HCENTER = 1;
    public static final int VCENTER = 2;
    public static final int LEFT = 4;
    public static final int RIGHT = 8;
    public static final int TOP = 16;
    public static final int BOTTOM = 32;
    public static final int BASELINE = 64;
    public static final int SOLID = 0;
    public static final int DOTTED = 1;

    private final Bitmap bitmap;
    private final android.graphics.Canvas canvas;
    private final Paint fill = new Paint();
    private final Paint stroke = new Paint();
    private final RectF rect = new RectF();
    private final Path path = new Path();

    private int color;
    private int translateX;
    private int translateY;
    private int clipLeft;
    private int clipTop;
    private int clipRight;
    private int clipBottom;
    private int strokeStyle = SOLID;
    private Font font = Font.getDefaultFont();

    public Graphics(Bitmap bitmap) {
        this.bitmap = bitmap;
        this.canvas = new android.graphics.Canvas(bitmap);
        fill.setAntiAlias(false);
        fill.setStyle(Paint.Style.FILL);
        stroke.setAntiAlias(false);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(1f);
        reset();
    }

    /** Runtime hook: back to the state a MIDlet finds at the start of paint(). */
    public final Graphics reset() {
        translateX = 0;
        translateY = 0;
        clipLeft = 0;
        clipTop = 0;
        clipRight = bitmap.getWidth();
        clipBottom = bitmap.getHeight();
        strokeStyle = SOLID;
        font = Font.getDefaultFont();
        setColor(0);
        return this;
    }

    private void prepare() {
        canvas.restoreToCount(1);
        canvas.save();
        canvas.clipRect(clipLeft, clipTop, clipRight, clipBottom);
        canvas.translate(translateX, translateY);
    }

    public void translate(int x, int y) {
        translateX += x;
        translateY += y;
    }

    public int getTranslateX() {
        return translateX;
    }

    public int getTranslateY() {
        return translateY;
    }

    public int getColor() {
        return color;
    }

    public int getRedComponent() {
        return (color >> 16) & 0xFF;
    }

    public int getGreenComponent() {
        return (color >> 8) & 0xFF;
    }

    public int getBlueComponent() {
        return color & 0xFF;
    }

    public int getGrayScale() {
        return (getRedComponent() + getGreenComponent() + getBlueComponent()) / 3;
    }

    public void setColor(int red, int green, int blue) {
        if (((red | green | blue) & 0xFFFFFF00) != 0) {
            throw new IllegalArgumentException("Color component out of range");
        }
        setColor((red << 16) | (green << 8) | blue);
    }

    public void setColor(int rgb) {
        color = rgb & 0xFFFFFF;
        fill.setColor(0xFF000000 | color);
        stroke.setColor(0xFF000000 | color);
    }

    public void setGrayScale(int value) {
        setColor(value, value, value);
    }

    public Font getFont() {
        return font;
    }

    public void setFont(Font font) {
        this.font = font == null ? Font.getDefaultFont() : font;
    }

    public int getStrokeStyle() {
        return strokeStyle;
    }

    public void setStrokeStyle(int style) {
        if (style != SOLID && style != DOTTED) {
            throw new IllegalArgumentException();
        }
        strokeStyle = style;
        stroke.setPathEffect(style == DOTTED ? new android.graphics.DashPathEffect(new float[] {2f, 2f}, 0f) : null);
    }

    public int getClipX() {
        return clipLeft - translateX;
    }

    public int getClipY() {
        return clipTop - translateY;
    }

    public int getClipWidth() {
        return clipRight - clipLeft;
    }

    public int getClipHeight() {
        return clipBottom - clipTop;
    }

    public void setClip(int x, int y, int width, int height) {
        clipLeft = Math.max(0, x + translateX);
        clipTop = Math.max(0, y + translateY);
        clipRight = Math.min(bitmap.getWidth(), x + translateX + Math.max(0, width));
        clipBottom = Math.min(bitmap.getHeight(), y + translateY + Math.max(0, height));
    }

    public void clipRect(int x, int y, int width, int height) {
        clipLeft = Math.max(clipLeft, x + translateX);
        clipTop = Math.max(clipTop, y + translateY);
        clipRight = Math.min(clipRight, x + translateX + Math.max(0, width));
        clipBottom = Math.min(clipBottom, y + translateY + Math.max(0, height));
    }

    public void drawLine(int x1, int y1, int x2, int y2) {
        prepare();
        canvas.drawLine(x1 + 0.5f, y1 + 0.5f, x2 + 0.5f, y2 + 0.5f, stroke);
    }

    public void drawRect(int x, int y, int width, int height) {
        if (width < 0 || height < 0) {
            return;
        }
        prepare();
        rect.set(x + 0.5f, y + 0.5f, x + width + 0.5f, y + height + 0.5f);
        canvas.drawRect(rect, stroke);
    }

    public void fillRect(int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        prepare();
        canvas.drawRect(x, y, x + width, y + height, fill);
    }

    public void drawRoundRect(int x, int y, int width, int height, int arcWidth, int arcHeight) {
        prepare();
        rect.set(x + 0.5f, y + 0.5f, x + width + 0.5f, y + height + 0.5f);
        canvas.drawRoundRect(rect, arcWidth / 2f, arcHeight / 2f, stroke);
    }

    public void fillRoundRect(int x, int y, int width, int height, int arcWidth, int arcHeight) {
        prepare();
        rect.set(x, y, x + width, y + height);
        canvas.drawRoundRect(rect, arcWidth / 2f, arcHeight / 2f, fill);
    }

    public void drawArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
        prepare();
        rect.set(x + 0.5f, y + 0.5f, x + width + 0.5f, y + height + 0.5f);
        canvas.drawArc(rect, -startAngle, -arcAngle, false, stroke);
    }

    public void fillArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
        prepare();
        rect.set(x, y, x + width, y + height);
        canvas.drawArc(rect, -startAngle, -arcAngle, true, fill);
    }

    public void fillTriangle(int x1, int y1, int x2, int y2, int x3, int y3) {
        prepare();
        path.reset();
        path.moveTo(x1, y1);
        path.lineTo(x2, y2);
        path.lineTo(x3, y3);
        path.close();
        canvas.drawPath(path, fill);
    }

    public void drawString(String str, int x, int y, int anchor) {
        drawSubstring(str, 0, str.length(), x, y, anchor);
    }

    public void drawSubstring(String str, int offset, int len, int x, int y, int anchor) {
        Paint p = font.internalPaint();
        float width = p.measureText(str, offset, offset + len);
        float drawX = x;
        if ((anchor & HCENTER) != 0) {
            drawX = x - width / 2f;
        } else if ((anchor & RIGHT) != 0) {
            drawX = x - width;
        }
        Paint.FontMetrics m = p.getFontMetrics();
        float baseline;
        if ((anchor & BASELINE) != 0) {
            baseline = y;
        } else if ((anchor & BOTTOM) != 0) {
            baseline = y - m.descent;
        } else {
            baseline = y - m.ascent;
        }
        p.setColor(0xFF000000 | color);
        prepare();
        canvas.drawText(str, offset, offset + len, drawX, baseline, p);
    }

    public void drawChar(char character, int x, int y, int anchor) {
        drawString(String.valueOf(character), x, y, anchor);
    }

    public void drawChars(char[] data, int offset, int length, int x, int y, int anchor) {
        drawString(new String(data, offset, length), x, y, anchor);
    }

    public void drawImage(Image img, int x, int y, int anchor) {
        if (img == null) {
            throw new NullPointerException();
        }
        float drawX = x;
        float drawY = y;
        if ((anchor & HCENTER) != 0) {
            drawX = x - img.getWidth() / 2f;
        } else if ((anchor & RIGHT) != 0) {
            drawX = x - img.getWidth();
        }
        if ((anchor & VCENTER) != 0) {
            drawY = y - img.getHeight() / 2f;
        } else if ((anchor & BOTTOM) != 0) {
            drawY = y - img.getHeight();
        }
        prepare();
        canvas.drawBitmap(img.internalBitmap(), drawX, drawY, null);
    }

    public void drawRegion(Image src, int xSrc, int ySrc, int width, int height, int transform, int xDest, int yDest, int anchor) {
        float drawX = xDest;
        float drawY = yDest;
        boolean swapped = transform >= 4;
        int outW = swapped ? height : width;
        int outH = swapped ? width : height;
        if ((anchor & HCENTER) != 0) {
            drawX = xDest - outW / 2f;
        } else if ((anchor & RIGHT) != 0) {
            drawX = xDest - outW;
        }
        if ((anchor & VCENTER) != 0) {
            drawY = yDest - outH / 2f;
        } else if ((anchor & BOTTOM) != 0) {
            drawY = yDest - outH;
        }
        prepare();
        canvas.save();
        canvas.clipRect(drawX, drawY, drawX + outW, drawY + outH);
        Matrix matrix = Image.transformMatrix(transform, width, height);
        matrix.postTranslate(drawX - 0f, drawY - 0f);
        matrix.preTranslate(-xSrc, -ySrc);
        canvas.drawBitmap(src.internalBitmap(), matrix, null);
        canvas.restore();
    }

    public void drawRGB(int[] rgbData, int offset, int scanlength, int x, int y, int width, int height, boolean processAlpha) {
        int[] pixels = new int[width * height];
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                int p = rgbData[offset + row * scanlength + col];
                pixels[row * width + col] = processAlpha ? p : (p | 0xFF000000);
            }
        }
        prepare();
        canvas.drawBitmap(pixels, 0, width, x, y, width, height, true, null);
    }
}
