package javax.microedition.lcdui;

import com.swordfish.lemuroid.j2me.J2meRuntime;

public abstract class Canvas extends Displayable {
    public static final int UP = 1;
    public static final int LEFT = 2;
    public static final int RIGHT = 5;
    public static final int DOWN = 6;
    public static final int FIRE = 8;
    public static final int GAME_A = 9;
    public static final int GAME_B = 10;
    public static final int GAME_C = 11;
    public static final int GAME_D = 12;

    public static final int KEY_NUM0 = 48;
    public static final int KEY_NUM1 = 49;
    public static final int KEY_NUM2 = 50;
    public static final int KEY_NUM3 = 51;
    public static final int KEY_NUM4 = 52;
    public static final int KEY_NUM5 = 53;
    public static final int KEY_NUM6 = 54;
    public static final int KEY_NUM7 = 55;
    public static final int KEY_NUM8 = 56;
    public static final int KEY_NUM9 = 57;
    public static final int KEY_STAR = 42;
    public static final int KEY_POUND = 35;

    private boolean fullScreen;

    protected Canvas() {
    }

    protected abstract void paint(Graphics g);

    public boolean isDoubleBuffered() {
        return true;
    }

    public boolean hasPointerEvents() {
        return true;
    }

    public boolean hasPointerMotionEvents() {
        return true;
    }

    public boolean hasRepeatEvents() {
        return false;
    }

    public int getGameAction(int keyCode) {
        switch (keyCode) {
            case -1:
            case KEY_NUM2:
                return UP;
            case -2:
            case KEY_NUM8:
                return DOWN;
            case -3:
            case KEY_NUM4:
                return LEFT;
            case -4:
            case KEY_NUM6:
                return RIGHT;
            case -5:
            case KEY_NUM5:
                return FIRE;
            case KEY_NUM1:
                return GAME_A;
            case KEY_NUM3:
                return GAME_B;
            case KEY_NUM7:
                return GAME_C;
            case KEY_NUM9:
                return GAME_D;
            default:
                return 0;
        }
    }

    public int getKeyCode(int gameAction) {
        switch (gameAction) {
            case UP:
                return -1;
            case DOWN:
                return -2;
            case LEFT:
                return -3;
            case RIGHT:
                return -4;
            case FIRE:
                return -5;
            case GAME_A:
                return KEY_NUM1;
            case GAME_B:
                return KEY_NUM3;
            case GAME_C:
                return KEY_NUM7;
            case GAME_D:
                return KEY_NUM9;
            default:
                throw new IllegalArgumentException("Unknown game action " + gameAction);
        }
    }

    public String getKeyName(int keyCode) {
        switch (keyCode) {
            case -1:
                return "UP";
            case -2:
                return "DOWN";
            case -3:
                return "LEFT";
            case -4:
                return "RIGHT";
            case -5:
                return "SELECT";
            case -6:
                return "SOFT1";
            case -7:
                return "SOFT2";
            case -8:
                return "CLEAR";
            default:
                return String.valueOf((char) keyCode);
        }
    }

    protected void keyPressed(int keyCode) {
    }

    protected void keyReleased(int keyCode) {
    }

    protected void keyRepeated(int keyCode) {
    }

    protected void pointerPressed(int x, int y) {
    }

    protected void pointerReleased(int x, int y) {
    }

    protected void pointerDragged(int x, int y) {
    }

    protected void showNotify() {
    }

    protected void hideNotify() {
    }

    public final void repaint() {
        J2meRuntime.get().requestRepaint();
    }

    public final void repaint(int x, int y, int width, int height) {
        J2meRuntime.get().requestRepaint();
    }

    public final void serviceRepaints() {
        J2meRuntime.get().serviceRepaints();
    }

    public void setFullScreenMode(boolean mode) {
        fullScreen = mode;
    }

    // Runtime hooks. They are public because the runtime lives in another package.

    public final void internalPaint(Graphics g) {
        paint(g);
    }

    public final void internalKeyPressed(int keyCode) {
        keyPressed(keyCode);
    }

    public final void internalKeyReleased(int keyCode) {
        keyReleased(keyCode);
    }

    public final void internalKeyRepeated(int keyCode) {
        keyRepeated(keyCode);
    }

    public final void internalPointerPressed(int x, int y) {
        pointerPressed(x, y);
    }

    public final void internalPointerReleased(int x, int y) {
        pointerReleased(x, y);
    }

    public final void internalPointerDragged(int x, int y) {
        pointerDragged(x, y);
    }

    @Override
    public void internalShow() {
        showNotify();
    }

    @Override
    public void internalHide() {
        hideNotify();
    }
}
