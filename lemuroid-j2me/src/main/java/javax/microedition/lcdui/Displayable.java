package javax.microedition.lcdui;

import com.swordfish.lemuroid.j2me.J2meRuntime;
import java.util.ArrayList;
import java.util.List;

public abstract class Displayable {
    private String title;
    private CommandListener listener;
    private final List<Command> commands = new ArrayList<Command>();

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isShown() {
        return J2meRuntime.get().getCurrent() == this;
    }

    public int getWidth() {
        return J2meRuntime.get().getWidth();
    }

    public int getHeight() {
        return J2meRuntime.get().getHeight();
    }

    public void addCommand(Command cmd) {
        if (cmd != null && !commands.contains(cmd)) {
            commands.add(cmd);
        }
    }

    public void removeCommand(Command cmd) {
        commands.remove(cmd);
    }

    public void setCommandListener(CommandListener l) {
        this.listener = l;
    }

    protected void sizeChanged(int w, int h) {
    }

    /** Runtime hook: the commands in the order they were added. */
    public List<Command> internalCommands() {
        return commands;
    }

    /** Runtime hook: delivers a command to the listener. */
    public void internalFireCommand(Command c) {
        if (listener != null) {
            listener.commandAction(c, this);
        }
    }

    /** Runtime hook, called when this becomes the current screen. */
    public void internalShow() {
    }

    /** Runtime hook, called when this stops being the current screen. */
    public void internalHide() {
    }
}
