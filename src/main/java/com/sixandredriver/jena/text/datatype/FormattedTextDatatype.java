package com.sixandredriver.jena.text.datatype;

import org.apache.jena.datatypes.BaseDatatype;
import org.apache.jena.datatypes.DatatypeFormatException;
import org.apache.jena.graph.impl.LiteralLabel;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FormattedTextDatatype extends BaseDatatype {
    
    public static final String URI = "https://com.sixandredriver.formattedText";
    public static final FormattedTextDatatype INSTANCE = new FormattedTextDatatype();
    
    private static final Pattern PARSE_PATTERN = Pattern.compile("\\{(.+?)\\}");
    private static final Pattern PROPERTY_PATTERN = Pattern.compile("'([^']+)'='([^']+)'");
    
    private FormattedTextDatatype() {
        super(URI);
    }
    
    @Override
    public Object parse(String lexicalForm) throws DatatypeFormatException {
        try {
            Map<String, String> properties = parseFormattedText(lexicalForm);
            return new FormattedText(properties);
        } catch (Exception e) {
            throw new DatatypeFormatException(lexicalForm, this, "Invalid formatted text: " + e.getMessage());
        }
    }
    
    @Override
    public String unparse(Object value) {
        if (value instanceof FormattedText) {
            return ((FormattedText) value).toLexicalForm();
        }
        throw new DatatypeFormatException("Value is not a FormattedText: " + value);
    }
    
    @Override
    public boolean isValid(String lexicalForm) {
        try {
            parse(lexicalForm);
            return true;
        } catch (DatatypeFormatException e) {
            return false;
        }
    }
    
    @Override
    public boolean isEqual(LiteralLabel value1, LiteralLabel value2) {
        if (value1.getDatatypeURI().equals(URI) && value2.getDatatypeURI().equals(URI)) {
            return value1.getLexicalForm().equals(value2.getLexicalForm());
        }
        return false;
    }
    
    private Map<String, String> parseFormattedText(String lexicalForm) {
        Map<String, String> properties = new HashMap<>();
        
        Matcher mainMatcher = PARSE_PATTERN.matcher(lexicalForm);
        if (!mainMatcher.matches()) {
            throw new IllegalArgumentException("Lexical form must be in format {'key'='value',...}");
        }
        
        String content = mainMatcher.group(1);
        String[] parts = content.split(",");
        
        for (String part : parts) {
            Matcher propMatcher = PROPERTY_PATTERN.matcher(part.trim());
            if (propMatcher.matches()) {
                String key = propMatcher.group(1);
                String value = propMatcher.group(2);
                properties.put(key, value);
            } else {
                throw new IllegalArgumentException("Invalid property format: " + part);
            }
        }
        
        if (!properties.containsKey("text")) {
            throw new IllegalArgumentException("Formatted text must contain 'text' property");
        }
        
        return properties;
    }
}