package com.sixandredriver.jena.text.datatype;

import java.util.*;

public class FormattedText {
    
    private final Map<String, String> properties;
    
    public FormattedText(String text) {
        this.properties = new HashMap<>();
        this.properties.put("text", text);
    }
    
    public FormattedText(Map<String, String> properties) {
        if (properties == null || !properties.containsKey("text")) {
            throw new IllegalArgumentException("FormattedText must contain 'text' property");
        }
        this.properties = new HashMap<>(properties);
    }
    
    public FormattedText(FormattedText other) {
        this.properties = new HashMap<>(other.properties);
    }
    
    public String getText() {
        return properties.get("text");
    }
    
    public String getColor() {
        return properties.get("color");
    }
    
    public FormattedText withColor(String color) {
        FormattedText newText = new FormattedText(this);
        if (color != null) {
            newText.properties.put("color", color);
        } else {
            newText.properties.remove("color");
        }
        return newText;
    }
    
    public String getBackgroundColor() {
        return properties.get("backgroundColor");
    }
    
    public FormattedText withBackgroundColor(String backgroundColor) {
        FormattedText newText = new FormattedText(this);
        if (backgroundColor != null) {
            newText.properties.put("backgroundColor", backgroundColor);
        } else {
            newText.properties.remove("backgroundColor");
        }
        return newText;
    }
    
    public boolean isItalic() {
        return "true".equals(properties.get("italic"));
    }
    
    public FormattedText withItalic(boolean italic) {
        FormattedText newText = new FormattedText(this);
        newText.properties.put("italic", String.valueOf(italic));
        return newText;
    }
    
    public boolean isBold() {
        return "true".equals(properties.get("bold"));
    }
    
    public FormattedText withBold(boolean bold) {
        FormattedText newText = new FormattedText(this);
        newText.properties.put("bold", String.valueOf(bold));
        return newText;
    }
    
    public String getLink() {
        return properties.get("link");
    }
    
    public void setLink(String link) {
        if (link != null) {
            properties.put("link", link);
        } else {
            properties.remove("link");
        }
    }
    
    public FormattedText stripFormatting() {
        return new FormattedText(getText());
    }
    
    public String toLexicalForm() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        
        // Ensure text comes first for readability
        if (properties.containsKey("text")) {
            sb.append("'text'='").append(properties.get("text")).append("'");
            first = false;
        }
        
        // Add other properties in sorted order for consistency
        List<String> keys = new ArrayList<>(properties.keySet());
        keys.remove("text");
        Collections.sort(keys);
        
        for (String key : keys) {
            if (!first) {
                sb.append(",");
            }
            sb.append("'").append(key).append("'='").append(properties.get(key)).append("'");
            first = false;
        }
        
        sb.append("}");
        return sb.toString();
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        FormattedText that = (FormattedText) obj;
        return Objects.equals(properties, that.properties);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(properties);
    }
    
    @Override
    public String toString() {
        return toLexicalForm();
    }
}