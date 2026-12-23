package javax.microedition.lcdui;

/** Placeholder so MIDlets that mention alerts still load. Alerts are not drawn yet. */
public class Alert extends Displayable {
    public static final int FOREVER = -2;

    private String text;
    private int timeout = FOREVER;

    public Alert(String title) {
        setTitle(title);
    }

    public Alert(String title, String alertText, Image alertImage, AlertType alertType) {
        setTitle(title);
        this.text = alertText;
    }

    public String getString() {
        return text;
    }

    public void setString(String str) {
        this.text = str;
    }

    public int getTimeout() {
        return timeout;
    }

    public void setTimeout(int time) {
        this.timeout = time;
    }
}
