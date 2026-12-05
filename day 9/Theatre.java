import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Theatre {
    private final String id;
    private final String name;
    private final String address;
    private final ArrayList<Screen> screens = new ArrayList<Screen>();

    public Theatre(String id, String name, String address) {
        if (id == null || id.trim().isEmpty() || name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Theatre ID and name are required.");
        }
        this.id = id;
        this.name = name;
        this.address = address;
    }

    public void addScreen(Screen screen) {
        if (screen == null || getScreen(screen.getId()) != null) {
            throw new IllegalArgumentException("Screen must be provided and have a unique ID.");
        }
        screens.add(screen);
    }

    public Screen getScreen(String screenId) {
        for (Screen screen : screens) {
            if (screen.getId().equals(screenId)) {
                return screen;
            }
        }
        return null;
    }

    public List<Screen> getScreens() {
        return Collections.unmodifiableList(screens);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }
}
