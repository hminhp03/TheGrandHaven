package com.grandhaven.dto.response;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO kết quả tìm kiếm và lọc các gói nghỉ dưỡng.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: UC06 (AF06-1, AF06-2)
 * BR: Không có
 * @author Phan Hải Minh
 */
public class PackageSearchResponse {
    private List<PackageCardDto> packages = new ArrayList<>();
    private List<String> suggestedGoals = new ArrayList<>();

    public PackageSearchResponse() {}

    public PackageSearchResponse(List<PackageCardDto> packages, List<String> suggestedGoals) {
        this.packages = packages != null ? packages : new ArrayList<>();
        this.suggestedGoals = suggestedGoals != null ? suggestedGoals : new ArrayList<>();
    }

    public List<PackageCardDto> getPackages() { return packages; }
    public void setPackages(List<PackageCardDto> packages) { this.packages = packages; }

    public List<String> getSuggestedGoals() { return suggestedGoals; }
    public void setSuggestedGoals(List<String> suggestedGoals) { this.suggestedGoals = suggestedGoals; }
}
