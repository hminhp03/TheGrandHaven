package com.grandhaven.dto.response;

/**
 * Account data download without credentials or health information.
 * Layer: DTO. Module: 1. UC: UC01, UC05. BR: BR-03.
 * @author TheGrandHaven Team
 */
public class AccountDataResponse {
    private String json;

    public String getJson() { return json; }
    public void setJson(String json) { this.json = json; }
}
