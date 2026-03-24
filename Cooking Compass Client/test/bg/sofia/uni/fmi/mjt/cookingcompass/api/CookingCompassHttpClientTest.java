package bg.sofia.uni.fmi.mjt.cookingcompass.api;

import bg.sofia.uni.fmi.mjt.cookingcompass.dto.Hit;
import bg.sofia.uni.fmi.mjt.cookingcompass.dto.PageLink;
import bg.sofia.uni.fmi.mjt.cookingcompass.dto.PageLinking;
import bg.sofia.uni.fmi.mjt.cookingcompass.dto.Recipe;
import bg.sofia.uni.fmi.mjt.cookingcompass.dto.RecipesResponse;
import bg.sofia.uni.fmi.mjt.cookingcompass.exception.CookingCompassClientException;
import com.google.gson.Gson;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CookingCompassHttpClientTest {
    private static RecipesResponse recipesResponse;
    private static String responseJson;
    private static URI simpleRequestUri;
    private static URI multiKeywordRequestUri;
    private static final Gson GSON = new Gson();
    private final HttpClient httpClient = mock(HttpClient.class);
    private CookingCompassHttpClient client;
    private static Recipe simpleRecipe = null;
    private static PageLink emptyLink;
    private static PageLinking emptyLinking;
    private static HttpResponse<String> response;

    @BeforeEach
    void initClient() throws IOException, InterruptedException {
        client = new CookingCompassHttpClient(httpClient);
    }

    @BeforeAll
    static void setup() throws URISyntaxException {
        List<String> testDietLabels = new ArrayList<>();
        testDietLabels.add("balanced");

        simpleRecipe = new Recipe("test",
                testDietLabels,
                null,
                10.00,
                null,
                null,
                null,
                null,
                0);

        emptyLink = new PageLink("", "");
        emptyLinking = new PageLinking(emptyLink, emptyLink);

        Hit[] testHits = new Hit[1];
        testHits[0] = new Hit(simpleRecipe, emptyLinking);

        simpleRequestUri = new URI("https://api.edamam.com/api/recipes/v2?type=public&app_id" +
                "=734554bf&app_key=520083d314bf536b232c35340aea0b96&q=Recipe1&field=label&field=" +
                "dietLabels&field=healthLabels&field=totalWeight&field=cuisineType&field=mealType&" +
                "field=dishType&field=ingredientLines");
        multiKeywordRequestUri = new URI("https://api.edamam.com/api/recipes/v2?type=public&" +
                "app_id=734554bf&app_key=520083d314bf536b232c35340aea0b96&q=keyword1%20keyword2&" +
                "field=label&field=dietLabels&field=healthLabels&field=totalWeight&field=cuisineType" +
                "&field=mealType&field=dishType&field=ingredientLines");
        recipesResponse = new RecipesResponse(0,
                1,
                1,
                emptyLinking,
                testHits);
        responseJson = GSON.toJson(recipesResponse, RecipesResponse.class);
        response = mock(HttpResponse.class);
    }

    @Test
    void testGetPagesSingleRecipeSuccess() throws IOException, InterruptedException, CookingCompassClientException {
        when(response.body()).thenReturn(responseJson);
        when(response.statusCode()).thenReturn(200);
        when(httpClient.send(any(), any())).thenReturn((HttpResponse) response);

        List<RecipesResult> result = client.getPages(simpleRequestUri);

        assertEquals(1,
                result.size(),
                "Response has retrieved an unexpected count of pages.");
        assertEquals(recipesResponse.getCount(),
                result.getFirst().recipeResults().size(),
                "Response has retrieved an unexpected count of recipes in page.");
        assertEquals(recipesResponse.getRecipes()[0].recipe().label(),
                result.getFirst().recipeResults().getFirst().label(),
                "Expected recipe name and actual do not match.");
    }

    @Test
    void testGetPagesMultipleKeywordsSingleRecipeSuccess() throws IOException,
            InterruptedException, CookingCompassClientException {
        when(response.body()).thenReturn(responseJson);
        when(response.statusCode()).thenReturn(200);
        when(httpClient.send(any(), any())).thenReturn((HttpResponse) response);

        List<RecipesResult> result = client.getPages(multiKeywordRequestUri);

        assertEquals(1,
                result.size(),
                "Response has retrieved an unexpected count of pages.");
        assertEquals(recipesResponse.getCount(),
                result.getFirst().recipeResults().size(),
                "Response has retrieved an unexpected count of recipes in page.");
        assertEquals(recipesResponse.getRecipes()[0].recipe().label(),
                result.getFirst().recipeResults().getFirst().label(),
                "Expected recipe name and actual do not match.");
    }

    void getTwoPagesSuccess(URI requestURI) throws IOException, InterruptedException, CookingCompassClientException {
        PageLink linkWithHref = new PageLink(requestURI.toString(), "");
        PageLinking linkingFirst = new PageLinking(emptyLink, linkWithHref);

        Hit[] firstPageHits = new Hit[20];
        for (int i = 0; i < 20; i++) {
            firstPageHits[i] = new Hit(simpleRecipe, linkingFirst);
        }
        Hit[] secondPageHits = new Hit[20];
        for (int i = 0; i < 20; i++) {
            secondPageHits[i] = new Hit(simpleRecipe, emptyLinking);
        }

        RecipesResponse firstPage = new RecipesResponse(0, 1, 20,
                linkingFirst, firstPageHits);
        RecipesResponse secondPage = new RecipesResponse(21, 40, 20,
                emptyLinking, secondPageHits);

        String firstPageJson = GSON.toJson(firstPage, RecipesResponse.class);
        String secondPageJson = GSON.toJson(secondPage, RecipesResponse.class);

        when(response.body()).thenReturn(firstPageJson, secondPageJson);
        when(response.statusCode()).thenReturn(200);
        when(httpClient.send(any(), any())).thenReturn((HttpResponse) response);

        List<RecipesResult> result = client.getPages(requestURI);

        assertEquals(2,
                result.size(),
                "Response has retrieved an unexpected count of pages.");

        assertEquals(firstPage.getCount(),
                result.getFirst().recipeResults().size(),
                "Response has retrieved an unexpected count of recipes in first page.");
        for (int i = 0; i < firstPage.getCount(); i++) {
            assertEquals(firstPage.getRecipes()[i].recipe().label(),
                    result.getFirst().recipeResults().get(i).label(),
                    "Expected and actual recipe name at index " + i + " of first page do not match.");
        }

        assertEquals(secondPage.getCount(),
                result.get(1).recipeResults().size(),
                "Response has retrieved an unexpected count of recipes in second page.");
        for (int i = 0; i < secondPage.getCount(); i++) {
            assertEquals(secondPage.getRecipes()[i].recipe().label(),
                    result.get(1).recipeResults().get(i).label(),
                    "Expected and actual recipe name at index " + i + " of second page do not match.");
        }
    }

    @Test
    void testGetTwoPagesMultipleKeywordsSuccess() throws IOException,
            InterruptedException, CookingCompassClientException {
        getTwoPagesSuccess(multiKeywordRequestUri);
    }

    @Test
    void testGetTwoPagesSimpleRequestSuccess() throws IOException,
            InterruptedException, CookingCompassClientException {
        getTwoPagesSuccess(simpleRequestUri);
    }

    @Test
    void testGetTwoPagesRequestWithParametersSuccess() throws IOException,
            InterruptedException, CookingCompassClientException {
        multiKeywordRequestUri = CookingCompassRequest.newRequest("keyword1 keyword2")
                .getWithParams(List.of(CookingCompassQueryParam.CALORIES)).build().uri();
        getTwoPagesSuccess(simpleRequestUri);
    }

    @Test
    void testGetRecipesWithInvalidRequest() throws IOException, InterruptedException {
        when(response.body()).thenReturn(responseJson);
        when(response.statusCode()).thenReturn(400);
        when(httpClient.send(any(), any())).thenReturn((HttpResponse) response);

        assertThrows(CookingCompassClientException.class, () -> client.getPages(simpleRequestUri),
                "CookingCompassClientException was expected for status code 400, but was not thrown.");
    }

    @Test
    void testGetRecipesInvalidUnauthorized() throws IOException, InterruptedException {
        when(response.body()).thenReturn(responseJson);
        when(response.statusCode()).thenReturn(401);
        when(httpClient.send(any(), any())).thenReturn((HttpResponse) response);

        assertThrows(CookingCompassClientException.class, () -> client.getPages(simpleRequestUri),
                "CookingCompassClientException: \"Authorization error\" " +
                        "was expected for status code 401, but was not thrown.");
    }

    @Test
    void testGetPagesNoResultsFromAPI() throws IOException, InterruptedException, CookingCompassClientException {
        Hit[] emptyHits = new Hit[0];
        RecipesResponse emptyResponse = new RecipesResponse(1,
                0,
                0,
                emptyLinking,
                emptyHits);
        String emptyResponseJson = GSON.toJson(emptyResponse, RecipesResponse.class);

        when(response.body()).thenReturn(emptyResponseJson);
        when(response.statusCode()).thenReturn(200);
        when(httpClient.send(any(), any())).thenReturn((HttpResponse) response);

        List<RecipesResult> result = client.getPages(simpleRequestUri);

        assertEquals(1,
                result.size(),
                "Response has retrieved an unexpected count of pages.");
        assertEquals(emptyResponse.getCount(),
                result.getFirst().recipeResults().size(),
                "Response has retrieved an unexpected count of recipes in page.");
    }

    void send11DifferentRequests() throws CookingCompassClientException {
        for (int i = 0; i <= 10; i++) {
            String keyword = "Request" + i;
            URI requestURI = CookingCompassRequest.newRequest(keyword).build().uri();
            List<RecipesResult> result = client.getPages(requestURI);
        }
    }

    @Test
    void testGetPagesTooManyRequests() throws IOException, InterruptedException {
        when(response.body()).thenReturn(responseJson);
        when(response.statusCode()).thenReturn(200);
        when(httpClient.send(any(), any())).thenReturn((HttpResponse) response);

        assertThrows(CookingCompassClientException.class, this::send11DifferentRequests,
                "CookingCompassClientException \"429 : Too many requests\" was expected but was not thrown.");
    }

    @Test
    void testGetResponseUnexpectedCode() throws IOException, InterruptedException {
        when(response.body()).thenReturn(responseJson);
        when(response.statusCode()).thenReturn(888);
        when(httpClient.send(any(), any())).thenReturn((HttpResponse) response);

        assertThrows(CookingCompassClientException.class, () -> client.getPages(simpleRequestUri),
                "CookingCompassClientException \"Unexpected response code from service.\" " +
                        "was expected but was not thrown.");
    }

    @Test
    void testGetPagesWithResponseNull() throws IOException, InterruptedException {
        when(response.body()).thenReturn(null);
        when(response.statusCode()).thenReturn(200);
        when(httpClient.send(any(), any())).thenReturn((HttpResponse) response);

        assertThrows(CookingCompassClientException.class, () -> client.getPages(simpleRequestUri),
                "CookingCompassClientException \"Unexpected response from recipes search service.\" " +
                        "was expected but was not thrown.");
    }

    @Test
    void testGetResponseWithURIWrongAPPKey() throws URISyntaxException {
        URI invalidURI = new URI("https://api.edamam.com/api/recipes/v2?type=public&app_id=734554bf&app_key=" +
                "520083d314bf536b232c35340aba0b96&q=keyword1%20keyword2&field=label&field=dietLabels&" +
                "field=healthLabels&field=totalWeight&field=cuisineType&field=mealType&field=dishType&" +
                "field=ingredientLines");

        assertThrows(CookingCompassClientException.class, () -> client.getPages(invalidURI),
                "CookingCompassClientException \"Response was null\" was expected but was not thrown.");
    }

    @Test
    void testGetPagesWithURIWrongAPPID() throws URISyntaxException {
        URI invalidURI = new URI("https://api.edamam.com/api/recipes/v2?type=public&app_id=734774bf&app_key=" +
                "520083d314bf536b232c35340aba0b96&q=keyword1%20keyword2&field=label&field=dietLabels&" +
                "field=healthLabels&field=totalWeight&field=cuisineType&field=mealType&field=dishType&" +
                "field=ingredientLines");

        assertThrows(CookingCompassClientException.class, () -> client.getPages(invalidURI),
                "CookingCompassClientException \"Response was null\" was expected but was not thrown.");
    }

    void requestAndCheck(URI requestURI) throws IOException, InterruptedException, CookingCompassClientException {
        when(response.body()).thenReturn(responseJson);
        when(response.statusCode()).thenReturn(200);
        when(httpClient.send(any(), any())).thenReturn((HttpResponse) response);

        List<RecipesResult> result = client.getPages(requestURI);

        assertEquals(1,
                result.size(),
                "Response has retrieved an unexpected count of pages.");
        assertEquals(recipesResponse.getCount(),
                result.getFirst().recipeResults().size(),
                "Response has retrieved an unexpected count of recipes in page.");
        assertEquals(recipesResponse.getRecipes()[0].recipe().label(),
                result.getFirst().recipeResults().getFirst().label(),
                "Expected recipe name and actual do not match.");
    }

    @Test
    void testGetPagesWithMealType() throws IOException, InterruptedException,
            CookingCompassClientException, URISyntaxException {
        URI requestUri = new URI("https://api.edamam.com/api/recipes/v2?type=public&app_id=734554bf&" +
                "app_key=520083d314bf536b232c35340aea0b96&q=keyword&mealType=snack&field=label&field=" +
                "dietLabels&field=healthLabels&field=totalWeight&field=cuisineType&field=mealType&field=" +
                "dishType&field=ingredientLines");

        requestAndCheck(requestUri);
    }

    @Test
    void testGetPagesWithHealthLabel() throws IOException, InterruptedException,
            CookingCompassClientException, URISyntaxException {
        URI requestUri = new URI("https://api.edamam.com/api/recipes/v2?type=public&app_id=734554bf&" +
                "app_key=520083d314bf536b232c35340aea0b96&q=keyword&health=paleo&field=label&" +
                "field=dietLabels&field=healthLabels&field=totalWeight&field=cuisineType&" +
                "field=mealType&field=dishType&field=ingredientLines");

        requestAndCheck(requestUri);
    }

    @Test
    void testGetPagesWithMealTypeAndHealthLabels() throws IOException, CookingCompassClientException,
            InterruptedException, URISyntaxException {
        URI requestUri = new URI("https://api.edamam.com/api/recipes/v2?type=public&app_id=734554bf&" +
                "app_key=520083d314bf536b232c35340aea0b96&q=keyword&health=paleo&field=label&" +
                "field=dietLabels&field=healthLabels&field=totalWeight&field=cuisineType&" +
                "field=mealType&field=dishType&field=ingredientLines");

        requestAndCheck(requestUri);
    }
}

