/**
 * Q5: Static Members, Multi-Branch Limitations, and Object Lifecycle / GC Eligibility.
 * Student: Srikrishna P | Reg No: 192511435
 */
public class StaticAndLifecycleDemo {

    static class TokenPatient {
        // Static (class-level) state shared across all instances in a single JVM
        private static int nextTokenSequence = 1;
        private static int totalRegisteredCount = 0;

        private final int tokenNumber;
        private final String name;

        public TokenPatient(String name) {
            this.tokenNumber = nextTokenSequence++;
            this.name = name;
            totalRegisteredCount++;
        }

        public static int getTotalRegisteredCount() {
            return totalRegisteredCount;
        }

        public static void resetDailyTokens() {
            nextTokenSequence = 1;
        }

        public int getTokenNumber() { return tokenNumber; }
        public String getName() { return name; }
    }

    public static void main(String[] args) {
        // Object creation & strong references
        TokenPatient p1 = new TokenPatient("Arun");
        TokenPatient p2 = new TokenPatient("Divya");
        System.out.println(p1.getName() + " -> Token #" + p1.getTokenNumber());
        System.out.println(p2.getName() + " -> Token #" + p2.getTokenNumber());
        System.out.println("Total Registered (static): " + TokenPatient.getTotalRegisteredCount());

        // Object lifecycle: making p1 eligible for Garbage Collection (GC)
        p1 = null; // original "Arun" object has no reachable strong references -> GC eligible
        p2 = new TokenPatient("Karthik"); // previous "Divya" object is also now unreachable -> GC eligible

        System.out.println("Latest p2 -> Token #" + p2.getTokenNumber());
        System.out.println("Total Registered remains: " + TokenPatient.getTotalRegisteredCount());
    }
}
