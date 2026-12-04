package clinic.ds;

import clinic.model.Appointment;

/**
 * Merge sort for appointments (من غير java.util).
 */
public class Sorter {

    private interface Order {
        /**
         * true لو a ييجي قبل b أو يساويه (عشان الترتيب يبقى stable).
         */
        boolean comesBefore(Appointment a, Appointment b);
    }

    /**
     * بالتاريخ وبعدين الوقت.
     */
    public static DynamicArray<Appointment> sortByDate(AppointmentLinkedList list) {
        return sorted(list, new Order() {
            public boolean comesBefore(Appointment a, Appointment b) {
                return compareDateTime(a, b) <= 0;
            }
        });
    }

    /**
     * بالدكتور، وجوه الدكتور بالتاريخ والوقت.
     */
    public static DynamicArray<Appointment> sortByDoctor(AppointmentLinkedList list) {
        return sorted(list, new Order() {
            public boolean comesBefore(Appointment a, Appointment b) {
                if (a.getDoctorId() != b.getDoctorId()) return a.getDoctorId() < b.getDoctorId();
                return compareDateTime(a, b) <= 0;
            }
        });
    }

    /**
     * بالحالة، وجوه الحالة بالتاريخ والوقت.
     */
    public static DynamicArray<Appointment> sortByStatus(AppointmentLinkedList list) {
        return sorted(list, new Order() {
            public boolean comesBefore(Appointment a, Appointment b) {
                if (a.getStatus() != b.getStatus()) {
                    return a.getStatus().ordinal() < b.getStatus().ordinal();
                }
                return compareDateTime(a, b) <= 0;
            }
        });
    }

    private static int compareDateTime(Appointment a, Appointment b) {
        int d = a.getDate().compareTo(b.getDate());
        return d != 0 ? d : a.getTime().compareTo(b.getTime());
    }

    /**
     * يرتب نسخة، فالليست الأصلية ما تتغيرش.
     */
    private static DynamicArray<Appointment> sorted(AppointmentLinkedList list, Order order) {
        DynamicArray<Appointment> out = new DynamicArray<>();
        if (list == null || list.size() == 0) return out;

        AppointmentLinkedList copy = new AppointmentLinkedList();
        MyIterator<Appointment> it = list.iterate();
        while (it.hasNext()) copy.addLast(it.next());

        AppointmentLinkedList.Node n = mergeSort(copy.head, order);
        for (; n != null; n = n.next) out.add(n.data);
        return out;
    }

    private static AppointmentLinkedList.Node mergeSort(AppointmentLinkedList.Node head, Order order) {
        if (head == null || head.next == null) return head;

        AppointmentLinkedList.Node slow = head;
        AppointmentLinkedList.Node fast = head.next;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        AppointmentLinkedList.Node mid = slow.next;
        slow.next = null;

        return merge(mergeSort(head, order), mergeSort(mid, order), order);
    }

    /**
     * بيربط نفس الـ nodes من غير ما يعمل جديدة.
     */
    private static AppointmentLinkedList.Node merge(AppointmentLinkedList.Node left,
                                                    AppointmentLinkedList.Node right,
                                                    Order order) {
        AppointmentLinkedList.Node dummy = new AppointmentLinkedList.Node(null);
        AppointmentLinkedList.Node tail = dummy;
        while (left != null && right != null) {
            if (order.comesBefore(left.data, right.data)) {
                tail.next = left;
                left = left.next;
            } else {
                tail.next = right;
                right = right.next;
            }
            tail = tail.next;
        }
        tail.next = (left != null) ? left : right;
        return dummy.next;
    }
}
