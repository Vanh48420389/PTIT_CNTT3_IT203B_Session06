class TicketPool {
    private final String roomName;
    private int ticketCount;
    private int currentTicketNumber = 1;

    public TicketPool(String roomName, int ticketCount) {
        this.roomName = roomName;
        this.ticketCount = ticketCount;
    }

    public String getRoomName() {
        return roomName;
    }

    public String takeTicket() {
        if (ticketCount > 0) {
            ticketCount--;
            String ticket = roomName + "-" + String.format("%03d", currentTicketNumber++);
            return ticket;
        }
        return null;
    }

    public void returnTicket() {
        ticketCount++;
        currentTicketNumber--;
    }

    public boolean hasTickets() {
        return ticketCount > 0;
    }
}

class BookingCounter {
    private final String counterName;

    public BookingCounter(String counterName) {
        this.counterName = counterName;
    }


    public void sellComboWithDeadlockRisk(TicketPool pool1, TicketPool pool2) {
        // Khóa pool 1
        synchronized (pool1) {
            String ticket1 = pool1.takeTicket();
            if (ticket1 != null) {
                System.out.println(counterName + ": Đã lấy vé " + ticket1);
            } else {
                System.out.println(counterName + ": Hết vé phòng " + pool1.getRoomName() + ", bán combo thất bại");
                return;
            }

            try { Thread.sleep(100); } catch (InterruptedException e) {}

            System.out.println(counterName + ": Đang chờ vé " + pool2.getRoomName() + "...");

            synchronized (pool2) {
                String ticket2 = pool2.takeTicket();
                if (ticket2 != null) {
                    System.out.println(counterName + " bán combo thành công: " + ticket1 + " & " + ticket2);
                } else {
                    pool1.returnTicket();
                    System.out.println(counterName + ": Hết vé phòng " + pool2.getRoomName() + ", đã trả lại vé " + ticket1 + ". Bán combo thất bại");
                }
            }
        }
    }

    /**
     * GIAI ĐOẠN 2: PHÒNG CHỐNG DEADLOCK
     * Luôn khóa các pool theo thứ tự tên phòng (A trước, B sau) để tránh vòng lặp chờ đợi.
     */
    public void sellComboSafe(TicketPool pool1, TicketPool pool2) {
        TicketPool firstLock = pool1.getRoomName().compareTo(pool2.getRoomName()) < 0 ? pool1 : pool2;
        TicketPool secondLock = pool1.getRoomName().compareTo(pool2.getRoomName()) < 0 ? pool2 : pool1;

        synchronized (firstLock) {
            synchronized (secondLock) {
                // Sau khi đã nắm giữ CẢ 2 KHÓA an toàn, ta mới bắt đầu xử lý nghiệp vụ
                if (!pool1.hasTickets() || !pool2.hasTickets()) {
                    System.out.println(counterName + ": Hết vé một trong hai phòng, bán combo thất bại");
                    return;
                }

                String ticket1 = pool1.takeTicket();
                String ticket2 = pool2.takeTicket();
                System.out.println(counterName + " bán combo thành công: " + ticket1 + " & " + ticket2);
            }
        }
    }
}

public class Bai1 {
    public static void main(String[] args) {
        boolean testDeadlock = true;

        System.out.println("=== BẮT ĐẦU CHƯƠNG TRÌNH ===");
        if (testDeadlock) {
            System.out.println("Chế độ: TEST DEADLOCK");
        } else {
            System.out.println("Chế độ: AN TOÀN (TRÁNH DEADLOCK)");
        }
        System.out.println("----------------------------");

        TicketPool roomA = new TicketPool("A", 10);
        TicketPool roomB = new TicketPool("B", 10);

        BookingCounter counter1 = new BookingCounter("Quầy 1");
        BookingCounter counter2 = new BookingCounter("Quầy 2");

        Thread thread1 = new Thread(() -> {
            if (testDeadlock) counter1.sellComboWithDeadlockRisk(roomA, roomB);
            else counter1.sellComboSafe(roomA, roomB);
        });

        Thread thread2 = new Thread(() -> {
            if (testDeadlock) counter2.sellComboWithDeadlockRisk(roomB, roomA);
            else counter2.sellComboSafe(roomA, roomB); // Đã an toàn thì truyền tham số thứ tự nào cũng không sao
        });

        thread1.start();
        thread2.start();

        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("=== KẾT THÚC CHƯƠNG TRÌNH ===");
    }
}