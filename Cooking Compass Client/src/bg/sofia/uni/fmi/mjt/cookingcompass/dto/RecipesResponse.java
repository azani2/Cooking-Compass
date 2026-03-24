package bg.sofia.uni.fmi.mjt.cookingcompass.dto;

import com.google.gson.annotations.SerializedName;

public class RecipesResponse {
    private int from;
    private int to;
    private int count;
    @SerializedName("_links")
    private PageLinking pageLinking;
    private Hit[] hits;

    public RecipesResponse(int from, int to, int count, PageLinking pages, Hit[] hits) {
        this.to = to;
        this.from = from;
        this.count = count;
        this.pageLinking = pages;
        this.hits = hits;
    }

    public int getFrom() {
        return from;
    }

    public int getTo() {
        return to;
    }

    public int getCount() {
        return count;
    }

    public PageLinking getPageLinking() {
        return pageLinking;
    }

    public Hit[] getRecipes() {
        return hits;
    }

    public void setFrom(int from) {
        this.from = from;
    }

    public void setTo(int to) {
        this.to = to;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public void setPageLinking(PageLinking pageLinking) {
        this.pageLinking = pageLinking;
    }

    public void setHits(Hit[] hits) {
        this.hits = hits;
    }

}
