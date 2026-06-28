package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SiteSettingResponse {
    private String key;
    private SiteSettingValue value;

    public static class SiteSettingValue {
        private String image;
        private String link;

        public String getImage() { return image; }
        public void setImage(String image) { this.image = image; }

        public String getLink() { return link; }
        public void setLink(String link) { this.link = link; }
    }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public SiteSettingValue getValue() { return value; }
    public void setValue(SiteSettingValue value) { this.value = value; }
}