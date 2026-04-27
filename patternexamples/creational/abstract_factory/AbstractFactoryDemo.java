package patternexamples.creational.abstract_factory;

/**
 * ABSTRACT FACTORY PATTERN (GoF)
 * 
 * Intent: Create FAMILIES of related objects without specifying concrete classes.
 *         Factory of factories — each factory produces a consistent set of products.
 * 
 * Key difference from Factory Method:
 * - Factory Method: ONE product, subclass decides which
 * - Abstract Factory: MULTIPLE related products, entire family swapped together
 * 
 * When to use:
 * - Cross-platform UI (Windows buttons + Windows checkboxes vs Mac buttons + Mac checkboxes)
 * - Database abstraction (MySQL connection + MySQL statement vs Postgres connection + Postgres statement)
 * - Theme systems (dark theme icons + dark colors vs light theme icons + light colors)
 * 
 * JDK examples:
 * - javax.xml.parsers.DocumentBuilderFactory
 * - javax.xml.transform.TransformerFactory
 * 
 * Spring: different DataSource factories for different databases
 */

// ========== ABSTRACT PRODUCTS ==========
interface Button {
    void render();
    void onClick();
}

interface Checkbox {
    void render();
    boolean isChecked();
}

interface TextField {
    void render();
    String getValue();
}

// ========== WINDOWS FAMILY ==========
class WindowsButton implements Button {
    public void render() { System.out.println("[Windows] Rendering flat button with Segoe UI font"); }
    public void onClick() { System.out.println("[Windows] Button clicked — Win32 event dispatched"); }
}

class WindowsCheckbox implements Checkbox {
    public void render() { System.out.println("[Windows] Rendering square checkbox with checkmark"); }
    public boolean isChecked() { return true; }
}

class WindowsTextField implements TextField {
    public void render() { System.out.println("[Windows] Rendering bordered text field"); }
    public String getValue() { return "Windows input"; }
}

// ========== MAC FAMILY ==========
class MacButton implements Button {
    public void render() { System.out.println("[Mac] Rendering rounded button with SF Pro font"); }
    public void onClick() { System.out.println("[Mac] Button clicked — Cocoa event dispatched"); }
}

class MacCheckbox implements Checkbox {
    public void render() { System.out.println("[Mac] Rendering rounded checkbox with blue tint"); }
    public boolean isChecked() { return false; }
}

class MacTextField implements TextField {
    public void render() { System.out.println("[Mac] Rendering borderless text field with shadow"); }
    public String getValue() { return "Mac input"; }
}

// ========== ABSTRACT FACTORY ==========
interface UIFactory {
    Button createButton();
    Checkbox createCheckbox();
    TextField createTextField();
}

// ========== CONCRETE FACTORIES ==========
class WindowsUIFactory implements UIFactory {
    public Button createButton() { return new WindowsButton(); }
    public Checkbox createCheckbox() { return new WindowsCheckbox(); }
    public TextField createTextField() { return new WindowsTextField(); }
}

class MacUIFactory implements UIFactory {
    public Button createButton() { return new MacButton(); }
    public Checkbox createCheckbox() { return new MacCheckbox(); }
    public TextField createTextField() { return new MacTextField(); }
}

// ========== CLIENT — works with abstract factory, doesn't know concrete types ==========
class LoginForm {
    private final Button loginButton;
    private final TextField usernameField;
    private final Checkbox rememberMe;

    // Injected factory — entire UI family swapped at once
    public LoginForm(UIFactory factory) {
        this.loginButton = factory.createButton();
        this.usernameField = factory.createTextField();
        this.rememberMe = factory.createCheckbox();
    }

    public void render() {
        System.out.println("--- Login Form ---");
        usernameField.render();
        rememberMe.render();
        loginButton.render();
        loginButton.onClick();
    }
}

// ========== WHAT BREAKS ==========
// 1. Adding new product (e.g., Slider) → must add to UIFactory interface + ALL concrete factories
//    This violates OCP for the factory interface — tradeoff of Abstract Factory
// 2. Mixing families (WindowsButton + MacCheckbox) → inconsistent UI. Factory prevents this
// 3. Without Abstract Factory: client code has if/else for every component → scattered platform checks

public class AbstractFactoryDemo {
    public static void main(String[] args) {
        // Simulate OS detection
        String os = System.getProperty("os.name").toLowerCase();
        UIFactory factory;

        if (os.contains("mac")) {
            factory = new MacUIFactory();
        } else {
            factory = new WindowsUIFactory();
        }

        // Client code is platform-agnostic
        LoginForm form = new LoginForm(factory);
        form.render();

        System.out.println("\n--- Force Mac UI ---");
        LoginForm macForm = new LoginForm(new MacUIFactory());
        macForm.render();
    }
}
