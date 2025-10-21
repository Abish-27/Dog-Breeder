package dogapi;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.util.*;
import java.net.URLEncoder;


/**
 * BreedFetcher implementation that relies on the dog.ceo API.
 * Note that all failures get reported as BreedNotFoundException
 * exceptions to align with the requirements of the BreedFetcher interface.
 */
public class DogApiBreedFetcher implements BreedFetcher {
    private final OkHttpClient client = new OkHttpClient();

    /**
     * Fetch the list of sub breeds for the given breed from the dog.ceo API.
     * @param breed the breed to fetch sub breeds for
     * @return list of sub breeds for the given breed
     * @throws BreedNotFoundException if the breed does not exist (or if the API call fails for any reason)
     */
    @Override
    public List<String> getSubBreeds(String breed) {
// TODO Task 1: Complete this method based on its provided documentation
// and the documentation for the dog.ceo API. You may find it helpful
// to refer to the examples of using OkHttpClient from the last lab,
// as well as the code for parsing JSON responses.
// return statement included so that the starter code can compile and run.
        // Validate input early
        if (breed == null || breed.isBlank()) {
            throw new BreedFetcher.BreedNotFoundException("(empty)");
        }

        String safe = URLEncoder.encode(breed.trim().toLowerCase(), StandardCharsets.UTF_8);
        String url = "https://dog.ceo/api/breed/" + safe + "/list";

        Request request = new Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new BreedFetcher.BreedNotFoundException(breed);
            }

            String json = response.body().string();
            JSONObject obj = new JSONObject(json);

            String status = obj.optString("status", "");
            if (!"success".equalsIgnoreCase(status)) {
                throw new BreedFetcher.BreedNotFoundException(breed);
            }

            JSONArray arr = obj.optJSONArray("message");
            if (arr == null) {
                throw new BreedFetcher.BreedNotFoundException(breed);
            }

            List<String> out = new ArrayList<>(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                String sub = arr.optString(i, null);
                if (sub != null) {
                    out.add(sub);
                }
            }
            return out;

        } catch (IOException | org.json.JSONException e) {
            throw new BreedFetcher.BreedNotFoundException(breed);
        }
    }
}