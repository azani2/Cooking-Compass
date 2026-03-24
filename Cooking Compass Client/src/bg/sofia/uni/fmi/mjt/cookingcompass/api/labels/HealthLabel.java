package bg.sofia.uni.fmi.mjt.cookingcompass.api.labels;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

public enum HealthLabel {
    DEFAULT(""),
    ALCOHOL_COCKTAIL("alcohol-cocktail"),
    ALCOHOL_FREE("alcohol-free"),
    CELERY_FREE("celery-free"),
    CRUSTACEAN_FREE("crustcean-free"),
    DAIRY_FREE("dairy-free"),
    DASH("dash"),
    EGG_FREE("egg-free"),
    FISH_FREE("fish-free"),
    FODMAP_FREE("fodmap-free"),
    GLUTEN_FREE("gluten-free"),
    IMMUNO_SUPPORTIVE("immuno-supportive"),
    KETO_FRIENDLY("keto-friendly"),
    KIDNEY_FRIENDLY("kidney-friendly"),
    KOSHER("kosher"),
    LOW_POTASSIUM("low-potassium"),
    LUPINE_FREE("lupine-free"),
    MEDITERRANEAN("mediterranean"),
    MOLLUSK_FREE("mollusk-free"),
    MUSTARD_FREE("mustard-free"),
    NO_OIL_ADDED("no-oil-added"),
    PALEO("paleo"),
    PEANUT_FREE("peanut-free"),
    PESCATARIAN("pescatarian"),
    PORK_FREE("pork-free"),
    RED_MEAT_FREE("red-meat-free"),
    SESAME_FREE("sesame-free"),
    SHELLFISH_FREE("shellfish-free"),
    SOY_FREE("soy-free"),
    SUGAR_CONSCIOUS("sugar-conscious"),
    SULFITE_FREE("sulfite-free"),
    TREE_NUT_FREE("tree-nut-free"),
    VEGAN("vegan"),
    VEGETARIAN("vegetarian"),
    WHEAT_FREE("wheat-free");

    final String name;

    public String healthLabel() {
        return name;
    }

    HealthLabel(String name) {
        this.name = name;
    }

    public static Collection<String> healthLabelsNames(Collection<HealthLabel> toParse) {
        if (toParse == null) {
            throw new IllegalArgumentException("List of enums was null.");
        }
        return toParse.stream().map(HealthLabel::healthLabel).toList();
    }

    public static HealthLabel of(String s) {
        return HealthLabel.valueOf(s.replaceAll("[- ]", "_").toUpperCase());
    }

    public static List<HealthLabel> toHealthLabels(Collection<String> toParse) {
        if (toParse == null) {
            return Collections.emptyList();
        }
        return toParse.stream()
            .map(s -> HealthLabel.of(s.toLowerCase()))
            .toList();
    }
}
