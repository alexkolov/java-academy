import java.util.Map;

public class Main {
    public static void main(String[] args) {
        // In production you would pass System.getenv() – here we simulate the variables
        // that docker run -e … or a compose file would set.
        Map<String, String> env = Map.of(
                "DATABASE_URL", "jdbc:postgresql://db:5432/shop",
                "PORT", "9090",
                "DEBUG", "TRUE");

        AppConfig config = AppConfig.fromEnv(env);
        System.out.println(config);
    }
}
