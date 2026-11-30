import java.util.ListResourceBundle;

// Base bundle (English) – like messages.properties. Used when nothing more specific exists.
public class Messages extends ListResourceBundle {
    @Override
    protected Object[][] getContents() {
        return new Object[][] {
            {"greeting", "Hello, {0}!"},
            {"premium", "Monthly premium: {0,number,#,##0.00} EUR"},
            {"claims", "You have {0,choice,0#no open claims|1#one open claim|1<{0,number,integer} open claims}."},
        };
    }
}
