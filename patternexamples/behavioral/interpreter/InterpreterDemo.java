package patternexamples.behavioral.interpreter;

import java.util.Map;

/**
 * INTERPRETER PATTERN (GoF)
 * 
 * Intent: Define a grammar for a language and provide an interpreter to evaluate sentences.
 *         Each grammar rule becomes a class. Builds an Abstract Syntax Tree (AST).
 * 
 * When to use:
 * - Simple domain-specific languages (DSL) — discount rules, search queries, math expressions
 * - Grammar is simple and doesn't change often
 * - Performance is not critical (interpreters are slow for complex grammars)
 * 
 * JDK examples:
 * - java.util.regex.Pattern — regex is a language, Pattern interprets it
 * - java.text.Format subclasses (MessageFormat, DateFormat)
 * - javax.el.ExpressionFactory (JSP Expression Language)
 * - SQL is interpreted by JDBC drivers
 * 
 * Spring: SpEL (Spring Expression Language) — @Value("#{systemProperties['user.name']}")
 * 
 * Note: Rarely used directly — most use parser generators (ANTLR) for complex grammars
 */

// ========== EXPRESSION INTERFACE (Abstract Syntax Tree node) ==========
interface Expression {
    boolean interpret(Map<String, Object> context);
}

// ========== TERMINAL EXPRESSIONS (leaf nodes — evaluate directly) ==========
class EqualsExpression implements Expression {
    private final String variable;
    private final Object value;

    public EqualsExpression(String variable, Object value) {
        this.variable = variable;
        this.value = value;
    }

    @Override
    public boolean interpret(Map<String, Object> context) {
        Object actual = context.get(variable);
        return value.equals(actual);
    }

    @Override
    public String toString() { return variable + " == " + value; }
}

class GreaterThanExpression implements Expression {
    private final String variable;
    private final double threshold;

    public GreaterThanExpression(String variable, double threshold) {
        this.variable = variable;
        this.threshold = threshold;
    }

    @Override
    public boolean interpret(Map<String, Object> context) {
        Object val = context.get(variable);
        if (val instanceof Number) {
            return ((Number) val).doubleValue() > threshold;
        }
        return false;
    }

    @Override
    public String toString() { return variable + " > " + threshold; }
}

class ContainsExpression implements Expression {
    private final String variable;
    private final String substring;

    public ContainsExpression(String variable, String substring) {
        this.variable = variable;
        this.substring = substring;
    }

    @Override
    public boolean interpret(Map<String, Object> context) {
        Object val = context.get(variable);
        return val instanceof String && ((String) val).contains(substring);
    }

    @Override
    public String toString() { return variable + " contains '" + substring + "'"; }
}

// ========== NON-TERMINAL EXPRESSIONS (composite nodes — combine other expressions) ==========
class AndExpression implements Expression {
    private final Expression left;
    private final Expression right;

    public AndExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean interpret(Map<String, Object> context) {
        return left.interpret(context) && right.interpret(context);
    }

    @Override
    public String toString() { return "(" + left + " AND " + right + ")"; }
}

class OrExpression implements Expression {
    private final Expression left;
    private final Expression right;

    public OrExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean interpret(Map<String, Object> context) {
        return left.interpret(context) || right.interpret(context);
    }

    @Override
    public String toString() { return "(" + left + " OR " + right + ")"; }
}

class NotExpression implements Expression {
    private final Expression expression;

    public NotExpression(Expression expression) {
        this.expression = expression;
    }

    @Override
    public boolean interpret(Map<String, Object> context) {
        return !expression.interpret(context);
    }

    @Override
    public String toString() { return "NOT(" + expression + ")"; }
}

// ========== WHAT BREAKS ==========
// 1. Complex grammars → too many classes, hard to maintain. Use parser generators (ANTLR) instead
// 2. Performance: tree traversal for every evaluation. For hot paths, compile to bytecode instead
// 3. No optimization — same subexpression evaluated multiple times. Add caching if needed
// 4. Error handling: invalid expressions fail silently. Add validation/error reporting

public class InterpreterDemo {
    public static void main(String[] args) {
        // Build discount rule: (category == "electronics" AND amount > 5000) OR userType == "premium"
        Expression rule = new OrExpression(
            new AndExpression(
                new EqualsExpression("category", "electronics"),
                new GreaterThanExpression("amount", 5000)
            ),
            new EqualsExpression("userType", "premium")
        );

        System.out.println("Rule: " + rule);

        // Test with different contexts
        Map<String, Object> order1 = Map.of("category", "electronics", "amount", 75999.0, "userType", "regular");
        System.out.println("\nOrder 1: " + order1);
        System.out.println("Eligible for discount? " + rule.interpret(order1)); // true (electronics AND > 5000)

        Map<String, Object> order2 = Map.of("category", "clothing", "amount", 999.0, "userType", "premium");
        System.out.println("\nOrder 2: " + order2);
        System.out.println("Eligible for discount? " + rule.interpret(order2)); // true (premium user)

        Map<String, Object> order3 = Map.of("category", "clothing", "amount", 500.0, "userType", "regular");
        System.out.println("\nOrder 3: " + order3);
        System.out.println("Eligible for discount? " + rule.interpret(order3)); // false

        // Another rule: product name contains "Laptop" AND NOT(userType == "blocked")
        Expression rule2 = new AndExpression(
            new ContainsExpression("productName", "Laptop"),
            new NotExpression(new EqualsExpression("userType", "blocked"))
        );

        System.out.println("\n\nRule 2: " + rule2);
        Map<String, Object> order4 = Map.of("productName", "Laptop Pro 16", "userType", "regular");
        System.out.println("Order 4: " + order4);
        System.out.println("Matches? " + rule2.interpret(order4)); // true
    }
}
