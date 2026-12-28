/**
 * Q8: Abstract Classes, Multiple Interfaces, and Default/Static Interface Methods.
 * Student: Srikrishna P | Reg No: 192511435
 */
public class AbstractionAndInterfacesDemo {

    interface QueueEligible {
        int getPriorityRank();

        // Default method: shared formatting without forcing every implementer to rewrite it
        default String getQueueLabel() {
            return "Priority-" + getPriorityRank();
        }

        // Static utility method on interface
        static boolean isUrgentRank(int rank) {
            return rank == 1;
        }
    }

    interface Payable {
        double computePayableAmount();
    }

    interface Notifiable {
        void sendNotification(String message);
    }

    // Abstract class holding shared state and partial implementation
    static abstract class AbstractPatient implements QueueEligible, Payable, Notifiable {
        protected final String id;
        protected final String name;
        protected final double baseFee;

        protected AbstractPatient(String id, String name, double baseFee) {
            this.id = id;
            this.name = name;
            this.baseFee = baseFee;
        }

        @Override
        public void sendNotification(String message) {
            System.out.println("[SMS to " + name + " (" + id + ")]: " + message);
        }
    }

    static class EmergencyCase extends AbstractPatient {
        public EmergencyCase(String id, String name, double baseFee) {
            super(id, name, baseFee);
        }

        @Override
        public int getPriorityRank() { return 1; }

        @Override
        public double computePayableAmount() { return baseFee + 250.0; }
    }

    static class ScheduledCase extends AbstractPatient {
        private final boolean senior;

        public ScheduledCase(String id, String name, double baseFee, boolean senior) {
            super(id, name, baseFee);
            this.senior = senior;
        }

        @Override
        public int getPriorityRank() { return senior ? 2 : 3; }

        @Override
        public double computePayableAmount() { return senior ? baseFee * 0.80 : baseFee; }
    }

    public static void main(String[] args) {
        AbstractPatient[] list = {
            new EmergencyCase("P201", "Vikram", 500.0),
            new ScheduledCase("P202", "Meenakshi", 500.0, true)
        };

        for (AbstractPatient p : list) {
            System.out.println(p.name + " | " + p.getQueueLabel()
                    + " | Urgent=" + QueueEligible.isUrgentRank(p.getPriorityRank())
                    + " | Payable=Rs. " + p.computePayableAmount());
            p.sendNotification("Your token is ready.");
        }
    }
}
