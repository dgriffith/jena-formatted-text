package com.sixandredriver.jena.text;

import com.sixandredriver.jena.text.datatype.FormattedTextDatatype;
import com.sixandredriver.jena.text.functions.*;
import org.apache.jena.datatypes.TypeMapper;
import org.apache.jena.sparql.function.FunctionRegistry;

public class FormattedTextExtension {
    
    private static boolean initialized = false;
    
    public static synchronized void init() {
        if (initialized) {
            return;
        }
        
        // Register the custom datatype
        TypeMapper.getInstance().registerDatatype(FormattedTextDatatype.INSTANCE);
        
        // Register custom functions
        FunctionRegistry registry = FunctionRegistry.get();
        
        registry.put(WithColorFunction.URI, WithColorFunction.class);
        registry.put(WithBackgroundColorFunction.URI, WithBackgroundColorFunction.class);
        registry.put(BoldFunction.URI, BoldFunction.class);
        registry.put(ItalicFunction.URI, ItalicFunction.class);
        registry.put(StripFormattingFunction.URI, StripFormattingFunction.class);
        registry.put(WithLinkFunction.URI, WithLinkFunction.class);
        
        initialized = true;
    }
    
    public static boolean isInitialized() {
        return initialized;
    }
}