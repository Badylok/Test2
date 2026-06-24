import java.util.HashMap;
import java.util.Map;

public class Repository<K, T extends Identifiable<K>> {
    private final Map<K, T> items = new HashMap<>();



