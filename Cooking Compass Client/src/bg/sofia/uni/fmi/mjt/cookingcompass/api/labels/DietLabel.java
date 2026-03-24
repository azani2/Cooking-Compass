package bg.sofia.uni.fmi.mjt.cookingcompass.api.labels;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

public enum DietLabel {
    DEFAULT(""),
    BALANCED("balanced"),
    HIGH_FIBER("high-fiber"),
    HIGH_PROTEIN("high-protein"),
    LOW_CARB("low-carb"),
    LOW_FAT("low-fat"),
    LOW_SODIUM("low-sodium");

    final String name;

    DietLabel(String name) {
        this.name = name;
    }

    public static Collection<String> dietLabelsNames(Collection<DietLabel> toParse) {
        if (toParse == null) {
            throw new IllegalArgumentException("List of enums was null.");
        }
        return toParse.stream().map(DietLabel::dietLabel).toList();
    }

    public static DietLabel of(String s) {
        return DietLabel.valueOf(s.replaceAll("-", "_").toUpperCase());
    }

    public static List<DietLabel> toDietLabels(Collection<String> toParse) {
        if (toParse == null) {
            return Collections.emptyList();
        }
        return toParse.stream()
            .map(s -> DietLabel.of(s.toLowerCase()))
            .toList();
    }

    public String dietLabel() {
        return name;
    }
}
