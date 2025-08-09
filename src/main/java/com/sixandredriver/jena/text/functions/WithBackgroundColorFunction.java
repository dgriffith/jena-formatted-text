package com.sixandredriver.jena.text.functions;

import com.sixandredriver.jena.text.datatype.FormattedText;
import com.sixandredriver.jena.text.datatype.FormattedTextDatatype;
import org.apache.jena.graph.Node;
import org.apache.jena.graph.NodeFactory;
import org.apache.jena.sparql.expr.NodeValue;
import org.apache.jena.sparql.function.FunctionBase2;

public class WithBackgroundColorFunction extends FunctionBase2 {
    
    public static final String URI = "https://com.sixandredriver/fn/withBackgroundColor";
    
    @Override
    public NodeValue exec(NodeValue v1, NodeValue v2) {
        if (!v2.isString()) {
            throw new IllegalArgumentException("Second argument must be a string (backgroundColor)");
        }
        
        String backgroundColor = v2.getString();
        
        if (v1.getNode().getLiteralDatatypeURI() != null && 
            v1.getNode().getLiteralDatatypeURI().equals(FormattedTextDatatype.URI)) {
            // Already formatted text
            FormattedText formattedText = (FormattedText) v1.getNode().getLiteralValue();
            FormattedText newText = formattedText.withBackgroundColor(backgroundColor);
            Node node = NodeFactory.createLiteral(newText.toLexicalForm(), FormattedTextDatatype.INSTANCE);
            return NodeValue.makeNode(node);
        } else if (v1.isString()) {
            // Plain string, convert to formatted text
            FormattedText formattedText = new FormattedText(v1.getString());
            FormattedText newText = formattedText.withBackgroundColor(backgroundColor);
            Node node = NodeFactory.createLiteral(newText.toLexicalForm(), FormattedTextDatatype.INSTANCE);
            return NodeValue.makeNode(node);
        } else {
            throw new IllegalArgumentException("First argument must be a string or formatted text");
        }
    }
}