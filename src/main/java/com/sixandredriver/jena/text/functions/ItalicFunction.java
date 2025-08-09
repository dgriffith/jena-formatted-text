package com.sixandredriver.jena.text.functions;

import com.sixandredriver.jena.text.datatype.FormattedText;
import com.sixandredriver.jena.text.datatype.FormattedTextDatatype;
import org.apache.jena.graph.Node;
import org.apache.jena.graph.NodeFactory;
import org.apache.jena.sparql.expr.NodeValue;
import org.apache.jena.sparql.function.FunctionBase1;

public class ItalicFunction extends FunctionBase1 {
    
    public static final String URI = "https://com.sixandredriver/fn/italic";
    
    @Override
    public NodeValue exec(NodeValue v) {
        if (v.getNode().getLiteralDatatypeURI() != null && 
            v.getNode().getLiteralDatatypeURI().equals(FormattedTextDatatype.URI)) {
            // Already formatted text
            FormattedText formattedText = (FormattedText) v.getNode().getLiteralValue();
            FormattedText newText = formattedText.withItalic(true);
            Node node = NodeFactory.createLiteral(newText.toLexicalForm(), FormattedTextDatatype.INSTANCE);
            return NodeValue.makeNode(node);
        } else if (v.isString()) {
            // Plain string, convert to formatted text
            FormattedText formattedText = new FormattedText(v.getString());
            FormattedText newText = formattedText.withItalic(true);
            Node node = NodeFactory.createLiteral(newText.toLexicalForm(), FormattedTextDatatype.INSTANCE);
            return NodeValue.makeNode(node);
        } else {
            throw new IllegalArgumentException("Argument must be a string or formatted text");
        }
    }
}