import java.util.ListResourceBundle;

// German – like messages_de.properties.
public class Messages_de extends ListResourceBundle {
    @Override
    protected Object[][] getContents() {
        return new Object[][] {
            {"greeting", "Hallo, {0}!"},
            {"premium", "Monatsbeitrag: {0,number,#,##0.00} €"},
            {"claims", "Sie haben {0,choice,0#keine offenen Schäden|1#einen offenen Schaden|1<{0,number,integer} offene Schäden}."},
        };
    }
}
