package com.sixandredriver.jena.text.examples;

import com.sixandredriver.jena.text.FormattedTextExtension;
import com.sixandredriver.jena.text.datatype.FormattedText;
import com.sixandredriver.jena.text.datatype.FormattedTextDatatype;
import org.apache.jena.query.*;
import org.apache.jena.rdf.model.*;

public class FormattedTextExample {
    
    public static void main(String[] args) {
        // Initialize the extension
        FormattedTextExtension.init();
        
        // Example 1: Creating formatted text literals directly
        System.out.println("=== Example 1: Direct Creation ===");
        FormattedText ft = new FormattedText("Hello Jena!")
            .withColor("blue")
            .withBackgroundColor("yellow")
            .withBold(true)
            .withItalic(false);
        
        System.out.println("Formatted text: " + ft.toLexicalForm());
        System.out.println("Text content: " + ft.getText());
        System.out.println("Color: " + ft.getColor());
        System.out.println();
        
        // Example 2: Using in RDF Model
        System.out.println("=== Example 2: RDF Model Usage ===");
        Model model = ModelFactory.createDefaultModel();
        Resource subject = model.createResource("http://example.org/document1");
        Property hasTitle = model.createProperty("http://example.org/hasTitle");
        
        Literal formattedLiteral = model.createTypedLiteral(
            ft.toLexicalForm(), 
            FormattedTextDatatype.INSTANCE
        );
        
        model.add(subject, hasTitle, formattedLiteral);
        
        // Write the model
        model.write(System.out, "TURTLE");
        System.out.println();
        
        // Example 3: Using SPARQL functions
        System.out.println("=== Example 3: SPARQL Functions ===");
        String queryStr = """
            PREFIX fn: <https://com.sixandredriver/fn/>
            PREFIX ex: <http://example.org/>
            
            SELECT ?original ?formatted ?plain WHERE {
                # Start with plain text
                BIND("Important Notice" AS ?original)
                
                # Apply formatting
                BIND(fn:withColor(?original, "red") AS ?step1)
                BIND(fn:withBackgroundColor(?step1, "white") AS ?step2)
                BIND(fn:bold(?step2) AS ?formatted)
                
                # Strip formatting
                BIND(fn:strip_formatting(?formatted) AS ?plain)
            }
            """;
        
        Query query = QueryFactory.create(queryStr);
        try (QueryExecution qe = QueryExecutionFactory.create(query, model)) {
            ResultSet results = qe.execSelect();
            while (results.hasNext()) {
                QuerySolution solution = results.nextSolution();
                System.out.println("Original: " + solution.get("original"));
                System.out.println("Formatted: " + solution.get("formatted"));
                System.out.println("Plain: " + solution.get("plain"));
            }
        }
        System.out.println();
        
        // Example 4: Chaining multiple formatting operations
        System.out.println("=== Example 4: Chained Formatting ===");
        String chainedQuery = """
            PREFIX fn: <https://com.sixandredriver/fn/>
            
            SELECT ?result WHERE {
                BIND(fn:italic(fn:bold(fn:withColor("Warning!", "orange"))) AS ?result)
            }
            """;
        
        Query chainedQ = QueryFactory.create(chainedQuery);
        try (QueryExecution qe = QueryExecutionFactory.create(chainedQ, model)) {
            ResultSet results = qe.execSelect();
            while (results.hasNext()) {
                QuerySolution solution = results.nextSolution();
                RDFNode node = solution.get("result");
                if (node.isLiteral() && node.asLiteral().getDatatypeURI().equals(FormattedTextDatatype.URI)) {
                    FormattedText formatted = (FormattedText) node.asLiteral().getValue();
                    System.out.println("Chained result: " + formatted.toLexicalForm());
                    System.out.println("  Text: " + formatted.getText());
                    System.out.println("  Color: " + formatted.getColor());
                    System.out.println("  Bold: " + formatted.isBold());
                    System.out.println("  Italic: " + formatted.isItalic());
                }
            }
        }
    }
}