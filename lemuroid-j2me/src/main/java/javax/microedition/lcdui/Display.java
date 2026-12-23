package javax.microedition.lcdui;

import com.swordfish.lemuroid.j2me.J2meRuntime;
import javax.microedition.midlet.MIDlet;

public class Display {
    public static final int LIST_ELEMENT = 1;
    public static final int CHOICE_GROUP_ELEMENT = 2;
    public static final int ALERT = 3;
    public static final int COLOR_BACKGROUND = 0;
    public static final int COLOR_FOREGROUND = 1;
    public static final int COLOR_HIGHLIGHTED_BACKGROUND = 2;
    public static final int COLOR_HIGHLIGHTED_FOREGROUND = 3;
    public static final int COLOR_BORDER = 4;
    public static final int COLOR_HIGHLIGHTED_BORDER = 5;

    private static final Display INSTANCE = new Display();

    private Display() {
    }

    public static Display getDisplay(MIDlet m) {
        return INSTANCE;
    }

    public Displayable getCurrent() {
        return J2meRuntime.get().getCurrent();
    }

    public void setCurrent(Displayable d) {
        J2meRuntime.get().setCurrent(d);
    }

    public void setCurrent(Alert alert, Displayable next) {
        J2meRuntime.get().setCurrent(next);
    }

    public void callSerially(Runnable r) {
        J2meRuntime.get().post(r);
    }

    public boolean isColor() {
        return true;
    }

    public int numColors() {
        return 1 << 24;
    }

    public int numAlphaLevels() {
        return 256;
    }

    public int getColor(int colorSpecifier) {
        return colorSpecifier == COLOR_BACKGROUND ? 0xFFFFFF : 0x000000;
    }

    public int getBorderStyle(boolean highlighted) {
        return 0;
    }

    public boolean flashBacklight(int duration) {
        return false;
    }

    public boolean vibrate(int duration) {
        J2meRuntime.get().vibrate(duration);
        return true;
    }
}
