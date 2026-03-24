package bg.sofia.uni.fmi.mjt.cookingcompass.api;

import bg.sofia.uni.fmi.mjt.cookingcompass.api.labels.HealthLabel;
import bg.sofia.uni.fmi.mjt.cookingcompass.api.labels.MealType;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CookingCompassRequest {

    private static final String APP_KEY_PARAM = "app_key";
    private static final String APP_ID_PARAM = "app_id";
    private static final String TYPE_PARAM = "type";

    private static final String APP_KEY = "520083d314bf536b232c35340aea0b96";
    private static final String APP_ID = "734554bf";
    private static final String TYPE = "public";

    private static final String API_ENDPOINT_SCHEME = "https";
    private static final String API_ENDPOINT_HOST = "api.edamam.com";
    private static final String API_ENDPOINT_PATH = "/api/recipes/v2";

    private static final String KEYWORDS_PARAM = "q";
    private static final String MEAL_TYPE_PARAM = "mealType";
    private static final String HEALTH_LABEL_PARAM = "health";
    private static final String FIELD_PARAM = "field";

    private static final List<CookingCompassQueryParam> DEFAULT_PARAMS = List.of(
            CookingCompassQueryParam.LABEL,
            CookingCompassQueryParam.DIET_LABELS,
            CookingCompassQueryParam.HEALTH_LABELS,
            CookingCompassQueryParam.TOTAL_WEIGHT,
            CookingCompassQueryParam.CUISINE_TYPE,
            CookingCompassQueryParam.MEAL_TYPE,
            CookingCompassQueryParam.DISH_TYPE,
            CookingCompassQueryParam.INGREDIENT_LINES);

    private final List<String> keywords;
    private final List<MealType> mealTypes;
    private final List<HealthLabel> healthLabels;
    private final List<CookingCompassQueryParam> params;

    private CookingCompassRequest(CookingCompassRequestBuilder builder) {
        this.keywords = builder.keywords;
        this.mealTypes = builder.mealTypes;
        this.healthLabels = builder.healthLabels;
        this.params = builder.params;
    }

    public static CookingCompassRequestBuilder newRequest(String... keywords) {
        return new CookingCompassRequestBuilder(keywords);
    }

    public URI uri() {
        try {
            return new URI(
                API_ENDPOINT_SCHEME,
                API_ENDPOINT_HOST,
                API_ENDPOINT_PATH,
                getEndpointQuery(),
                null);
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    private void addQueryArrayParam(StringBuilder builder, String paramName, Collection<String> paramValues) {
        for (String value : paramValues) {
            addQueryParam(builder, paramName, value);
        }
    }

    private void addQueryParam(StringBuilder builder, String paramName, String paramValue) {
        builder.append(paramName);
        builder.append("=");
        builder.append(paramValue);
        builder.append("&");
    }

    private String getEndpointQuery() {
        StringBuilder queryBuilder = new StringBuilder();
        addQueryParam(queryBuilder, TYPE_PARAM, TYPE);
        addQueryParam(queryBuilder, APP_ID_PARAM, APP_ID);
        addQueryParam(queryBuilder, APP_KEY_PARAM, APP_KEY);
        if (keywords != null && !keywords.isEmpty()) {
            addQueryParam(queryBuilder, KEYWORDS_PARAM, String.join(", ", keywords));
        }

        if (mealTypes != null && !mealTypes.isEmpty() && !mealTypes.contains(MealType.DEFAULT)) {
            addQueryArrayParam(queryBuilder, MEAL_TYPE_PARAM, MealType.mealTypesNames(mealTypes));
        }

        if (healthLabels != null && !healthLabels.isEmpty() && !healthLabels.contains(HealthLabel.DEFAULT)) {
            addQueryArrayParam(queryBuilder,  HEALTH_LABEL_PARAM, HealthLabel.healthLabelsNames(healthLabels));
        }

        addQueryArrayParam(queryBuilder, FIELD_PARAM, CookingCompassQueryParam.paramsNames(params));
        return queryBuilder.deleteCharAt(queryBuilder.toString().length() - 1).toString();
    }

    public static class CookingCompassRequestBuilder {
        private final List<String> keywords;
        private List<MealType> mealTypes;
        private List<HealthLabel> healthLabels;
        private List<CookingCompassQueryParam> params;

        private CookingCompassRequestBuilder(String... keywords) {
            this.keywords = new ArrayList<>();
            this.keywords.addAll(List.of(keywords));
            this.params = new ArrayList<>();
            params.addAll(DEFAULT_PARAMS);
        }

        public CookingCompassRequestBuilder forMealTypes(List<MealType> mealTypes) {
            if (this.mealTypes == null ) {
                this.mealTypes = new ArrayList<>();
            }
            this.mealTypes.addAll(mealTypes);
            return this;
        }

        public CookingCompassRequestBuilder hasHealthLabels(List<HealthLabel> healthLabels) {
            if (this.healthLabels == null) {
                this.healthLabels = new ArrayList<>();
            }
            this.healthLabels.addAll(healthLabels);
            return this;
        }

        public CookingCompassRequestBuilder withKeywords(String... keywords) {
            this.keywords.addAll(List.of(keywords));
            return this;
        }

        public CookingCompassRequestBuilder getWithParams(List<CookingCompassQueryParam> params) {
            this.params.addAll(params);
            return this;
        }

        public CookingCompassRequest build() {
            return new CookingCompassRequest(this);
        }
    }
}
