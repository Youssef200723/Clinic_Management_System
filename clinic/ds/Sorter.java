package clinic.ds;

import clinic.model.Appointment;


public class Sorter {


    public static AppointmentLinkedList mergeSort(AppointmentLinkedList list) {
        if (list == null || list.size() <= 1) {
            return list;
        }
        list.head = mergeSortNode(list.head);
        // size لم يتغيّر
        return list;
    }

    private static AppointmentLinkedList.Node mergeSortNode(AppointmentLinkedList.Node head) {

        if (head == null || head.next == null) {
            return head;
        }


        AppointmentLinkedList.Node slow = head;
        AppointmentLinkedList.Node fast = head.next;

        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }


        AppointmentLinkedList.Node mid = slow.next;
        slow.next = null;


        AppointmentLinkedList.Node left = mergeSortNode(head);
        AppointmentLinkedList.Node right = mergeSortNode(mid);

        return merge(left, right);
    }

    private static AppointmentLinkedList.Node merge(AppointmentLinkedList.Node left,
                                                    AppointmentLinkedList.Node right) {
        DynamicArray<Appointment> temp = new DynamicArray<>();

        AppointmentLinkedList.Node i = left;
        AppointmentLinkedList.Node j = right;

        while (i != null && j != null) {
            if ((!i.data.getPaymentTime().isAfter(j.data.getPaymentTime()))){
                temp.add(i.data);
                i = i.next;
            } else {
                temp.add(j.data);
                j = j.next;
            }
        }

        while (i != null) {
            temp.add(i.data);
            i = i.next;
        }

        while (j != null) {
            temp.add(j.data);
            j = j.next;
        }

        if (temp.size() == 0) {
            return null;
        }

        AppointmentLinkedList.Node newHead = new AppointmentLinkedList.Node(temp.get(0));
        AppointmentLinkedList.Node cur = newHead;
        for (int k = 1; k < temp.size(); k++) {
            cur.next = new AppointmentLinkedList.Node(temp.get(k));
            cur = cur.next;
        }

        return newHead;
    }
}