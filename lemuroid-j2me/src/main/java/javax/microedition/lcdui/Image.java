package javax.microedition.lcdui;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import com.swordfish.lemuroid.j2me.J2meRuntime;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class Image {
    private final Bitmap bitmap;
    private final boolean mutable;

    private Image(Bitmap bitmap, boolean mutable) {
        this.bitmap = bitmap;
        this.mutable = mutable;
    }

    public static Image createImage(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException();
        }
        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bmp.eraseColor(0xFFFFFFFF);
        return new Image(bmp, true);
    }

    public static Image createImage(String name) throws IOException {
        InputStream in = J2meRuntime.get().openResource(name);
        if (in == null) {
            throw new IOException("Resource not found: " + name);
        }
        try {
            return createImage(in);
        } finally {
            in.close();
        }
    }

    public static Image createImage(InputStream stream) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int n;
        while ((n = stream.read(buffer)) > 0) {
            out.write(buffer, 0, n);
        }
        byte[] data = out.toByteArray();
        return createImage(data, 0, data.length);
    }

    public static Image createImage(byte[] imageData, int imageOffset, int imageLength) {
        Bitmap bmp = BitmapFactory.decodeByteArray(imageData, imageOffset, imageLength);
        if (bmp == null) {
            throw new IllegalArgumentException("Cannot decode image");
        }
        return new Image(bmp.copy(Bitmap.Config.ARGB_8888, false), false);
    }

    public static Image createImage(Image source) {
        return new Image(source.bitmap.copy(Bitmap.Config.ARGB_8888, false), false);
    }

    public static Image createImage(Image image, int x, int y, int width, int height, int transform) {
        Matrix matrix = transformMatrix(transform, width, height);
        Bitmap bmp = Bitmap.createBitmap(image.bitmap, x, y, width, height, matrix, false);
        return new Image(bmp.copy(Bitmap.Config.ARGB_8888, false), false);
    }

    public static Image createRGBImage(int[] rgb, int width, int height, boolean processAlpha) {
        int[] pixels = rgb;
        if (!processAlpha) {
            pixels = new int[rgb.length];
            for (int i = 0; i < rgb.length; i++) {
                pixels[i] = rgb[i] | 0xFF000000;
            }
        }
        return new Image(Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888), false);
    }

    public Graphics getGraphics() {
        if (!mutable) {
            throw new IllegalStateException("Image is immutable");
        }
        return new Graphics(bitmap);
    }

    public int getWidth() {
        return bitmap.getWidth();
    }

    public int getHeight() {
        return bitmap.getHeight();
    }

    public boolean isMutable() {
        return mutable;
    }

    public void getRGB(int[] rgbData, int offset, int scanlength, int x, int y, int width, int height) {
        bitmap.getPixels(rgbData, offset, scanlength, x, y, width, height);
    }

    /** Runtime hook: the pixels of this image. */
    public Bitmap internalBitmap() {
        return bitmap;
    }

    /** The MIDP sprite transforms as a matrix, for a region of the given size. */
    public static Matrix transformMatrix(int transform, int width, int height) {
        Matrix m = new Matrix();
        switch (transform) {
            case 1: // TRANS_MIRROR_ROT180
                m.postScale(1, -1);
                m.postTranslate(0, height);
                break;
            case 2: // TRANS_MIRROR
                m.postScale(-1, 1);
                m.postTranslate(width, 0);
                break;
            case 3: // TRANS_ROT180
                m.postRotate(180, width / 2f, height / 2f);
                break;
            case 4: // TRANS_MIRROR_ROT270
                m.postScale(-1, 1);
                m.postTranslate(width, 0);
                m.postRotate(270);
                m.postTranslate(0, width);
                break;
            case 5: // TRANS_ROT90
                m.postRotate(90);
                m.postTranslate(height, 0);
                break;
            case 6: // TRANS_ROT270
                m.postRotate(270);
                m.postTranslate(0, width);
                break;
            case 7: // TRANS_MIRROR_ROT90
                m.postScale(-1, 1);
                m.postTranslate(width, 0);
                m.postRotate(90);
                m.postTranslate(height, 0);
                break;
            default:
                break;
        }
        return m;
    }
}
