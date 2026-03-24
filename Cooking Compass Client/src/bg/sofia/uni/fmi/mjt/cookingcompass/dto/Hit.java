package bg.sofia.uni.fmi.mjt.cookingcompass.dto;

import com.google.gson.annotations.SerializedName;

public record Hit(Recipe recipe, @SerializedName("_links") PageLinking links) {

}
