class TicketPool1 {
    private final String roomName;
    private int ticketCount;
    private int currentTicketNumber = 1;

    public TicketPool1(String roomName, int initialTickets) {
        this.roomName = roomName;
        this.ticketCount = initialTickets;
    }

    public synchronized String sellTicket(String counterName) {
        while (ticketCount <= 0) {
            System.out.println(counterName + ": Hết vé phòng " + roomName + ", đang chờ...");
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }

        ticketCount--;
        String ticket = roomName + "-" + String.format("%03d", currentTicketNumber++);
        return ticket;
    }

    public synchronized void addTickets(int count) {
        ticketCount += count;
        System.out.println("\n[Nhà cung cấp]: Đã thêm " + count + " vé vào phòng " + roomName + "\n");
        notifyAll();
    }
}

class BookingCounter1 implements Runnable {
    private final String counterName;
    private final TicketPool1 pool;
    private final int ticketsToSell;

    public BookingCounter1(String counterName, TicketPool1 pool, int ticketsToSell) {
        this.counterName = counterName;
        this.pool = pool;
        this.ticketsToSell = ticketsToSell;
    }

    @Override
    public void run() {
        for (int i = 0; i < ticketsToSell; i++) {
            String ticket = pool.sellTicket(counterName);
            if (ticket != null) {
                System.out.println(counterName + " bán vé " + ticket);
            }

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

class Provider implements Runnable {
    private final TicketPool1 pool;

    public Provider(TicketPool1 pool) {
        this.pool = pool;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(2000);
            pool.addTickets(3);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

public class Bai2 {
    public static void main(String[] args) {
        TicketPool1 roomA = new TicketPool1("A", 2);
        TicketPool1 roomB = new TicketPool1("B", 5);

        Thread counter1 = new Thread(new BookingCounter1("Quầy 1", roomA, 4));
        Thread counter2 = new Thread(new BookingCounter1("Quầy 2", roomB, 3));

        Thread provider = new Thread(new Provider(roomA));

        System.out.println("=== BẮT ĐẦU MỞ BÁN ===");
        counter1.start();
        counter2.start();
        provider.start();
    }
}