package dogapi;

import java.util.*;

/**
 * This BreedFetcher caches fetch request results to improve performance and
 * lessen the load on the underlying data source. An implementation of BreedFetcher
 * must be provided. The number of calls to the underlying fetcher are recorded.
 *
 * If a call to getSubBreeds produces a BreedNotFoundException, then it is NOT cached
 * in this implementation. The provided tests check for this behaviour.
 *
 * The cache maps the name of a breed to its list of sub breed names.
 */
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
    public List<String> getSubBreeds(String breed) {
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
                cache.put(key, List.copyOf(result)); // store an unmodifiable snapshot
            }
            return new ArrayList<>(result);
        } catch (BreedNotFoundException e) {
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