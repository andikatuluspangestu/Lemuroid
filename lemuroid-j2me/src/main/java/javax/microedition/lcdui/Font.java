package javax.microedition.lcdui;

import android.graphics.Paint;
import android.graphics.Typeface;

public final class Font {
    public static final int FACE_SYSTEM = 0;
    public static final int FACE_MONOSPACE = 32;
    public static final int FACE_PROPORTIONAL = 64;
    public static final int STYLE_PLAIN = 0;
    public static final int STYLE_BOLD = 1;
    public static final int STYLE_ITALIC = 2;
    public static final int STYLE_UNDERLINED = 4;
    public static final int SIZE_MEDIUM = 0;
    public static final int SIZE_SMALL = 8;
    public static final int SIZE_LARGE = 16;
    public static final int FONT_STATIC_TEXT = 0;
    public static final int FONT_INPUT_TEXT = 1;

    private static final Font DEFAULT = new Font(FACE_SYSTEM, STYLE_PLAIN, SIZE_MEDIUM);

    private final int face;
    private final int style;
    private final int size;
    private final Paint paint = new Paint();

    private Font(int face, int style, int size) {
        this.face = face;
        this.style = style;
        this.size = size;
        paint.setAntiAlias(false);
        paint.setSubpixelText(false);
        int typefaceStyle = Typeface.NORMAL;
        if ((style & STYLE_BOLD) != 0 && (style & STYLE_ITALIC) != 0) {
            typefaceStyle = Typeface.BOLD_ITALIC;
        } else if ((style & STYLE_BOLD) != 0) {
            typefaceStyle = Typeface.BOLD;
        } else if ((style & STYLE_ITALIC) != 0) {
            typefaceStyle = Typeface.ITALIC;
        }
        Typeface base = face == FACE_MONOSPACE ? Typeface.MONOSPACE : Typeface.SANS_SERIF;
        paint.setTypeface(Typeface.create(base, typefaceStyle));
        paint.setUnderlineText((style & STYLE_UNDERLINED) != 0);
        float px;
        switch (size) {
            case SIZE_SMALL:
                px = 10f;
                break;
            case SIZE_LARGE:
                px = 16f;
                break;
            default:
                px = 12f;
                break;
        }
        paint.setTextSize(px);
    }

    public static Font getDefaultFont() {
        return DEFAULT;
    }

    public static Font getFont(int fontSpecifier) {
        return DEFAULT;
    }

    public static Font getFont(int face, int style, int size) {
        if (face == FACE_SYSTEM && style == STYLE_PLAIN && size == SIZE_MEDIUM) {
            return DEFAULT;
        }
        return new Font(face, style, size);
    }

    public int getStyle() {
        return style;
    }

    public int getSize() {
        return size;
    }

    public int getFace() {
        return face;
    }

    public boolean isPlain() {
        return style == STYLE_PLAIN;
    }

    public boolean isBold() {
        return (style & STYLE_BOLD) != 0;
    }

    public boolean isItalic() {
        return (style & STYLE_ITALIC) != 0;
    }

    public boolean isUnderlined() {
        return (style & STYLE_UNDERLINED) != 0;
    }

    public int getHeight() {
        Paint.FontMetrics m = paint.getFontMetrics();
        return (int) Math.ceil(m.descent - m.ascent);
    }

    public int getBaselinePosition() {
        return (int) Math.ceil(-paint.getFontMetrics().ascent);
    }

    public int charWidth(char ch) {
        return (int) Math.ceil(paint.measureText(String.valueOf(ch)));
    }

    public int charsWidth(char[] ch, int offset, int length) {
        return (int) Math.ceil(paint.measureText(ch, offset, length));
    }

    public int stringWidth(String str) {
        return (int) Math.ceil(paint.measureText(str));
    }

    public int substringWidth(String str, int offset, int len) {
        return (int) Math.ceil(paint.measureText(str, offset, offset + len));
    }

    /** Runtime hook: the paint that draws text in this font. */
    public Paint internalPaint() {
        return paint;
    }
}
