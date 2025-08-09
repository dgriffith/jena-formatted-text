package com.sixandredriver.jena.text;

import com.sixandredriver.jena.text.datatype.FormattedText;
import com.sixandredriver.jena.text.datatype.FormattedTextDatatype;
import org.apache.jena.graph.Node;
import org.apache.jena.graph.NodeFactory;
import org.apache.jena.query.*;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.RDFNode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FormattedTextTest {
    
    @BeforeAll
    public static void setup() {
        FormattedTextExtension.init();
    }
    
    @Test
    public void testFormattedTextCreation() {
        FormattedText ft = new FormattedText("Hello World");
        assertEquals("Hello World", ft.getText());
        assertNull(ft.getColor());
        assertFalse(ft.isBold());
        assertFalse(ft.isItalic());
    }
    
    @Test
    public void testFormattedTextWithProperties() {
        FormattedText ft = new FormattedText("Hello World")
            .withColor("red")
            .withBackgroundColor("white")
            .withBold(true)
            .withItalic(false);
        
        assertEquals("Hello World", ft.getText());
        assertEquals("red", ft.getColor());
        assertEquals("white", ft.getBackgroundColor());
        assertTrue(ft.isBold());
        assertFalse(ft.isItalic());
    }
    
    @Test
    public void testLexicalForm() {
        FormattedText ft = new FormattedText("Hello World")
            .withColor("red")
            .withBold(true);
        
        String lexical = ft.toLexicalForm();
        assertTrue(lexical.contains("'text'='Hello World'"));
        assertTrue(lexical.contains("'color'='red'"));
        assertTrue(lexical.contains("'bold'='true'"));
    }
    
    @Test
    public void testDatatype() {
        String lexicalForm = "{'text'='Hello World','color'='red','bold'='true'}";
        FormattedText ft = (FormattedText) FormattedTextDatatype.INSTANCE.parse(lexicalForm);
        
        assertEquals("Hello World", ft.getText());
        assertEquals("red", ft.getColor());
        assertTrue(ft.isBold());
    }
    
    @Test
    public void testStripFormatting() {
        FormattedText ft = new FormattedText("Hello World")
            .withColor("red")
            .withBold(true);
        
        FormattedText stripped = ft.stripFormatting();
        assertEquals("Hello World", stripped.getText());
        assertNull(stripped.getColor());
        assertFalse(stripped.isBold());
    }
    
    @Test
    public void testSPARQLFunctions() {
        Model model = ModelFactory.createDefaultModel();
        
        String queryStr = """
            PREFIX fn: <https://com.sixandredriver/fn/>
            SELECT ?result WHERE {
                BIND(fn:withColor("Hello World", "red") AS ?colored)
                BIND(fn:bold(?colored) AS ?bold)
                BIND(fn:strip_formatting(?bold) AS ?result)
            }
            """;
        
        Query query = QueryFactory.create(queryStr);
        try (QueryExecution qe = QueryExecutionFactory.create(query, model)) {
            ResultSet results = qe.execSelect();
            assertTrue(results.hasNext());
            
            QuerySolution solution = results.nextSolution();
            RDFNode resultNode = solution.get("result");
            assertEquals("Hello World", resultNode.asLiteral().getString());
        }
    }
    
    @Test
    public void testChainedFunctions() {
        Model model = ModelFactory.createDefaultModel();
        
        String queryStr = """
            PREFIX fn: <https://com.sixandredriver/fn/>
            SELECT ?result WHERE {
                BIND(fn:withColor("Test", "blue") AS ?step1)
                BIND(fn:withBackgroundColor(?step1, "yellow") AS ?step2)
                BIND(fn:italic(?step2) AS ?step3)
                BIND(fn:bold(?step3) AS ?result)
            }
            """;
        
        Query query = QueryFactory.create(queryStr);
        try (QueryExecution qe = QueryExecutionFactory.create(query, model)) {
            ResultSet results = qe.execSelect();
            assertTrue(results.hasNext());
            
            QuerySolution solution = results.nextSolution();
            RDFNode resultNode = solution.get("result");
            
            Node node = resultNode.asNode();
            assertEquals(FormattedTextDatatype.URI, node.getLiteralDatatypeURI());
            
            FormattedText ft = (FormattedText) node.getLiteralValue();
            assertEquals("Test", ft.getText());
            assertEquals("blue", ft.getColor());
            assertEquals("yellow", ft.getBackgroundColor());
            assertTrue(ft.isItalic());
            assertTrue(ft.isBold());
        }
    }
    
    @Test
    public void testLiteralCreation() {
        FormattedText ft = new FormattedText("Sample Text")
            .withColor("green")
            .withItalic(true);
        
        Node node = NodeFactory.createLiteral(ft.toLexicalForm(), FormattedTextDatatype.INSTANCE);
        
        assertEquals(FormattedTextDatatype.URI, node.getLiteralDatatypeURI());
        assertTrue(node.getLiteralValue() instanceof FormattedText);
        
        FormattedText parsed = (FormattedText) node.getLiteralValue();
        assertEquals("Sample Text", parsed.getText());
        assertEquals("green", parsed.getColor());
        assertTrue(parsed.isItalic());
    }
}