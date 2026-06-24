package test2;

public record Location(
        String id,
        String name,
        String countryCode,
        double latitude,
        double longitude,
        String timezone
) implements Identifiable<String> {

    @Override
    public String getId() {
        return id;
    }
}