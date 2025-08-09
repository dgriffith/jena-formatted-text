package com.sixandredriver.jena.text.functions;

import com.sixandredriver.jena.text.datatype.FormattedText;
import com.sixandredriver.jena.text.datatype.FormattedTextDatatype;
import org.apache.jena.sparql.expr.NodeValue;
import org.apache.jena.sparql.function.FunctionBase1;

public class StripFormattingFunction extends FunctionBase1 {
    
    public static final String URI = "https://com.sixandredriver/fn/strip_formatting";
    
    @Override
    public NodeValue exec(NodeValue v) {
        if (v.getNode().getLiteralDatatypeURI() != null && 
            v.getNode().getLiteralDatatypeURI().equals(FormattedTextDatatype.URI)) {
            // Formatted text - extract plain text
            FormattedText formattedText = (FormattedText) v.getNode().getLiteralValue();
            return NodeValue.makeString(formattedText.getText());
        } else if (v.isString()) {
            // Already plain string, return as is
            return v;
        } else {
            throw new IllegalArgumentException("Argument must be a string or formatted text");
        }
    }
}