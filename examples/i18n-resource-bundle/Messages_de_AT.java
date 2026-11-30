import java.util.ListResourceBundle;

// Austria – like messages_de_AT.properties. Only the differences; everything else comes from Messages_de.
public class Messages_de_AT extends ListResourceBundle {
    @Override
    protected Object[][] getContents() {
        return new Object[][] {
            {"greeting", "Grüß Gott, {0}!"},
        };
    }
}
