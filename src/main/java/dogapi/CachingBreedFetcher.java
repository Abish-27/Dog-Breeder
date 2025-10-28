package dogapi;

import java.util.*;

public class CachingBreedFetcher implements BreedFetcher {
    private final BreedFetcher delegate;
    private final Map<String, List<String>> cache = new HashMap<>();
    private int callsMade = 0;

    public CachingBreedFetcher(BreedFetcher fetcher) {
        if (fetcher == null) {
            throw new IllegalArgumentException("fetcher must not be null");
        }
        this.delegate = fetcher;
    }

    @Override
    public List<String> getSubBreeds(String breed) throws BreedFetcher.BreedNotFoundException {
        String key = normalize(breed);

        if (key != null) {
            List<String> cached = cache.get(key);
            if (cached != null) {
                return new ArrayList<>(cached);
            }
        }

        callsMade++;
        try {
            List<String> result = delegate.getSubBreeds(breed);
            if (key != null) {
                cache.put(key, List.copyOf(result));
            }
            return new ArrayList<>(result);
        } catch (BreedFetcher.BreedNotFoundException e) {
            throw e;
        }
    }

    public int getCallsMade() {
        return callsMade;
    }

    private static String normalize(String breed) {
        if (breed == null) return null;
        String trimmed = breed.trim();
        if (trimmed.isEmpty()) return null;
        return trimmed.toLowerCase(Locale.ROOT);
    }
}
