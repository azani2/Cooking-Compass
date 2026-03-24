package bg.sofia.uni.fmi.mjt.cookingcompass.api;

import bg.sofia.uni.fmi.mjt.cookingcompass.dto.Hit;
import bg.sofia.uni.fmi.mjt.cookingcompass.dto.Recipe;
import bg.sofia.uni.fmi.mjt.cookingcompass.dto.RecipeResult;
import bg.sofia.uni.fmi.mjt.cookingcompass.dto.RecipesResponse;
import bg.sofia.uni.fmi.mjt.cookingcompass.exception.CookingCompassClientException;
import bg.sofia.uni.fmi.mjt.cookingcompass.restrictions.TimedCounter;
import com.google.gson.Gson;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class CookingCompassHttpClient {
    private static final Gson GSON = new Gson();
    private static final int OK_STATUS_CODE = 200;
    private static final int BAD_REQUEST_STATUS_CODE = 400;
    private static final int FORBIDDEN_STATUS_CODE = 403;
    private static final int UNAUTHORIZED_STATUS_CODE = 401;

    private final HttpClient httpClient;

    private static final int MAX_PAGES_PER_REQUEST = 5;
    private static final int API_SMALL_SCALE_LIMIT = 10;
    private static final int API_LARGE_SCALE_LIMIT = 10000;
    private static final ChronoUnit SMALL_SCALE_RESTRICTION = ChronoUnit.MINUTES;
    private static final ChronoUnit LARGE_SCALE_RESTRICTION = ChronoUnit.MONTHS;
    private final TimedCounter smallLimitTracker =
            new TimedCounter(SMALL_SCALE_RESTRICTION, API_SMALL_SCALE_LIMIT);
    ;
    private final TimedCounter largeLimitTracker =
            new TimedCounter(LARGE_SCALE_RESTRICTION, API_LARGE_SCALE_LIMIT);
    ;
    private static final String REQUEST_LIMIT_REACHED_ERROR_CODE = "429";

    public CookingCompassHttpClient(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    private boolean canRequest() throws CookingCompassClientException {
        if (!smallLimitTracker.canIncrement() || !largeLimitTracker.canIncrement()) {
            throw new CookingCompassClientException(REQUEST_LIMIT_REACHED_ERROR_CODE,
                    "Too many requests.");
        }
        return true;
    }

    private void incrementLimitTrackers() {
        smallLimitTracker.increment();
        largeLimitTracker.increment();
    }

    private void applyTimeRestrictions() throws CookingCompassClientException {
        if (canRequest()) {
            incrementLimitTrackers();
        }
    }

    private void validateResponse(Object response) throws CookingCompassClientException {
        if (response == null) {
            throw new CookingCompassClientException("Unexpected response from recipes search service.");
        }
    }

    private RecipesResponse getResponse(URI requestURI) throws CookingCompassClientException {
        HttpResponse<String> response;
        try {
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(requestURI)
                    .build();
            applyTimeRestrictions();
            response = this.httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        } catch (CookingCompassClientException e) {
            throw new CookingCompassClientException(e.getErrorCode(), e.getErrorMessage());
        } catch (Exception e) {
            throw new CookingCompassClientException("Could not retrieve recipes.");
        }

        if (response == null) {
            throw new CookingCompassClientException("Response was null.");
        } else if (response.statusCode() == BAD_REQUEST_STATUS_CODE ||
                response.statusCode() == FORBIDDEN_STATUS_CODE) {
            throw new CookingCompassClientException(Integer.toString(response.statusCode()),
                    "Unexpected response from the service.");
        } else if (response.statusCode() == UNAUTHORIZED_STATUS_CODE) {
            throw new CookingCompassClientException(Integer.toString(UNAUTHORIZED_STATUS_CODE),
                    "Authorization error.");
        } else if (response.statusCode() == OK_STATUS_CODE) {
            RecipesResponse parsedResponse = GSON.fromJson(response.body(), RecipesResponse.class);
            validateResponse(parsedResponse);
            return parsedResponse;
        }
        throw new CookingCompassClientException("Unexpected response code from service.");
    }

    private boolean reachedPageLimit(int nextPageNumber, String linkToNext) {
        return nextPageNumber > MAX_PAGES_PER_REQUEST || linkToNext == null || linkToNext.isEmpty();
    }

    private List<RecipesResult> extractPages(RecipesResponse response) throws CookingCompassClientException {
        List<RecipesResult> results = new ArrayList<>();
        int currentPage = 1;
        String linkToNext;
        do {
            if (response.getPageLinking().next() == null) {
                linkToNext = "";
            } else {
                linkToNext = response.getPageLinking().next().href();
            }
            List<RecipeResult> recipeResultsOnCurrentPage = new ArrayList<>();
            for (Hit hit : response.getRecipes()) {
                Recipe current = hit.recipe();
                recipeResultsOnCurrentPage.add(RecipeResult.of(current));
            }
            results.add(new RecipesResult(recipeResultsOnCurrentPage));

            currentPage++;
            try {
                if (!reachedPageLimit(currentPage, linkToNext)) {
                    response = getResponse(new URI(linkToNext));
                }
            } catch (CookingCompassClientException e) {
                throw new RuntimeException(e);
            } catch (URISyntaxException e) {
                throw new CookingCompassClientException("Invalid URI string");
            }
        } while (!reachedPageLimit(currentPage, linkToNext));
        return results;
    }

    public List<RecipesResult> getPages(URI requestURI) throws CookingCompassClientException {
        RecipesResponse response = getResponse(requestURI);
        return extractPages(response);
    }
}
