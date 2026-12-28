import java.util.Arrays;

/**
 * Q3: Decision and Iteration Logic for Slot Allocation and Priority Queue Selection.
 * Student: Srikrishna P | Reg No: 192511435
 */
public class SlotAndQueueLogicDemo {

    static class QueueEntry {
        int token;
        String name;
        String category; // EMERGENCY, APPOINTMENT, WALK_IN
        int age;
        boolean served;

        QueueEntry(int token, String name, String category, int age) {
            this.token = token;
            this.name = name;
            this.category = category;
            this.age = age;
            this.served = false;
        }
    }

    // (a) Allocate next available appointment slot
    public static int allocateNextSlot(String[] slots, boolean[] isBooked, int preferredIndex) {
        if (slots == null || isBooked == null || slots.length == 0 || slots.length != isBooked.length) {
            return -1;
        }
        int start = Math.max(0, preferredIndex);
        for (int i = start; i < slots.length; i++) {
            if (!isBooked[i]) {
                isBooked[i] = true;
                return i; // return immediately once first free slot is found
            }
        }
        return -1; // no slot available
    }

    // (b) Select next patient from waiting queue using priority rules
    // Priority: 1=EMERGENCY, 2=SENIOR (age>=60), 3=APPOINTMENT, 4=WALK_IN
    public static QueueEntry selectNextPatient(QueueEntry[] queue) {
        if (queue == null || queue.length == 0) {
            return null;
        }
        QueueEntry best = null;
        int bestPriority = Integer.MAX_VALUE;

        for (int i = 0; i < queue.length; i++) {
            QueueEntry current = queue[i];
            if (current == null || current.served) {
                continue; // skip empty or already served entries
            }

            int priority = computePriority(current);
            if (priority < bestPriority) {
                bestPriority = priority;
                best = current;
                if (bestPriority == 1) {
                    break; // highest possible priority found; stop scanning
                }
            }
        }

        if (best != null) {
            best.served = true;
        }
        return best;
    }

    private static int computePriority(QueueEntry p) {
        switch (p.category) {
            case "EMERGENCY":
                return 1;
            case "APPOINTMENT":
                return (p.age >= 60) ? 2 : 3;
            case "WALK_IN":
                return (p.age >= 60) ? 2 : 4;
            default:
                return 4;
        }
    }

    public static void main(String[] args) {
        String[] slots = {"09:00", "09:30", "10:00", "10:30"};
        boolean[] booked = {true, true, false, false};

        int allocatedIdx = allocateNextSlot(slots, booked, 0);
        System.out.println("Allocated slot index: " + allocatedIdx +
                (allocatedIdx >= 0 ? " (" + slots[allocatedIdx] + ")" : " (FULL)"));
        System.out.println("Updated booked array: " + Arrays.toString(booked));

        QueueEntry[] queue = {
            new QueueEntry(101, "Arun", "WALK_IN", 28),
            new QueueEntry(102, "Lakshmi", "APPOINTMENT", 67),
            new QueueEntry(103, "Vikram", "EMERGENCY", 40),
            new QueueEntry(104, "Ramesh", "APPOINTMENT", 35)
        };

        System.out.println("\n=== Queue Serving Order ===");
        QueueEntry next;
        while ((next = selectNextPatient(queue)) != null) {
            System.out.println("Serving Token #" + next.token + " - " + next.name +
                    " [" + next.category + ", Age " + next.age + "]");
        }
    }
}
