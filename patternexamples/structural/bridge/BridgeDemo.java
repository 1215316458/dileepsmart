package patternexamples.structural.bridge;

/**
 * BRIDGE PATTERN (GoF)
 * 
 * Intent: Decouple an ABSTRACTION from its IMPLEMENTATION so both can vary independently.
 *         Prevents class explosion when you have M × N combinations.
 * 
 * Without Bridge: EmailUrgentNotification, EmailNormalNotification, SMSUrgentNotification, SMSNormalNotification...
 *                 M notification types × N channels = M×N classes!
 * With Bridge: M + N classes (abstraction + implementation vary independently)
 * 
 * When to use:
 * - Two orthogonal dimensions of variation (shape+color, notification+channel, device+remote)
 * - You want to switch implementations at runtime
 * - You want to avoid permanent binding between abstraction and implementation
 * 
 * JDK examples:
 * - JDBC: DriverManager (abstraction) + Driver implementations (MySQL, Postgres)
 * - java.util.logging: Handler (abstraction) + Formatter (implementation)
 * 
 * Spring: DataSource abstraction bridges to HikariCP, Tomcat DBCP, etc.
 */

// ========== IMPLEMENTATION INTERFACE (the "bridge") ==========
interface MessageChannel {
    void sendMessage(String recipient, String content);
    String getChannelName();
}

// ========== CONCRETE IMPLEMENTATIONS ==========
class EmailChannel implements MessageChannel {
    public void sendMessage(String recipient, String content) {
        System.out.println("  [EMAIL → " + recipient + "] " + content);
    }
    public String getChannelName() { return "Email"; }
}

class SMSChannel implements MessageChannel {
    public void sendMessage(String recipient, String content) {
        System.out.println("  [SMS → " + recipient + "] " + content.substring(0, Math.min(160, content.length())));
    }
    public String getChannelName() { return "SMS"; }
}

class SlackChannel implements MessageChannel {
    public void sendMessage(String recipient, String content) {
        System.out.println("  [SLACK → #" + recipient + "] " + content);
    }
    public String getChannelName() { return "Slack"; }
}

// ========== ABSTRACTION (holds reference to implementation) ==========
abstract class Notification {
    protected final MessageChannel channel; // THE BRIDGE

    public Notification(MessageChannel channel) {
        this.channel = channel;
    }

    abstract void send(String recipient, String message);
}

// ========== REFINED ABSTRACTIONS ==========
class UrgentNotification extends Notification {
    public UrgentNotification(MessageChannel channel) {
        super(channel);
    }

    @Override
    void send(String recipient, String message) {
        System.out.println("🚨 URGENT via " + channel.getChannelName() + ":");
        channel.sendMessage(recipient, "⚠️ URGENT: " + message);
        channel.sendMessage(recipient, "⚠️ REMINDER: " + message); // Sends twice for urgency
    }
}

class NormalNotification extends Notification {
    public NormalNotification(MessageChannel channel) {
        super(channel);
    }

    @Override
    void send(String recipient, String message) {
        System.out.println("📧 Normal via " + channel.getChannelName() + ":");
        channel.sendMessage(recipient, message);
    }
}

class ScheduledNotification extends Notification {
    private final String scheduleTime;

    public ScheduledNotification(MessageChannel channel, String scheduleTime) {
        super(channel);
        this.scheduleTime = scheduleTime;
    }

    @Override
    void send(String recipient, String message) {
        System.out.println("⏰ Scheduled (" + scheduleTime + ") via " + channel.getChannelName() + ":");
        channel.sendMessage(recipient, "[Scheduled: " + scheduleTime + "] " + message);
    }
}

// ========== WHAT BREAKS ==========
// 1. Without Bridge: 3 notification types × 3 channels = 9 classes
//    Adding WhatsApp channel → 3 more classes. Adding "Digest" notification → 3 more classes
// 2. With Bridge: 3 + 3 = 6 classes. Adding WhatsApp → 1 class. Adding Digest → 1 class
// 3. Bridge allows runtime switching: same UrgentNotification can use Email or SMS based on user preference

public class BridgeDemo {
    public static void main(String[] args) {
        // Same notification type, different channels
        Notification urgentEmail = new UrgentNotification(new EmailChannel());
        Notification urgentSMS = new UrgentNotification(new SMSChannel());
        Notification normalSlack = new NormalNotification(new SlackChannel());
        Notification scheduledEmail = new ScheduledNotification(new EmailChannel(), "9:00 AM");

        urgentEmail.send("user@example.com", "Server is down!");
        System.out.println();
        urgentSMS.send("+91-9876543210", "Server is down!");
        System.out.println();
        normalSlack.send("dev-alerts", "Deployment completed successfully");
        System.out.println();
        scheduledEmail.send("team@example.com", "Weekly report ready");
    }
}
