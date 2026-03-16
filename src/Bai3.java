class TicketPool2 {
    private final String roomName;
    private int ticketCount;
    private int currentTicketNumber = 1;

    public TicketPool2(String roomName, int initialTickets) {
        this.roomName = roomName;
        this.ticketCount = initialTickets;
    }

    public synchronized String sellTicket() {
        if (ticketCount > 0) {
            ticketCount--;
            return roomName + "-" + String.format("%03d", currentTicketNumber++);
        }
        return null;
    }

    public synchronized void addTickets(int count) {
        ticketCount += count;
    }

    public synchronized int getRemainingTickets() {
        return ticketCount;
    }
}

class BookingCounter2 implements Runnable {
    private final String counterName;
    private final TicketPool2 pool;
    private int soldCount = 0;
    private volatile boolean isRunning = true;

    public BookingCounter2(String counterName, TicketPool2 pool) {
        this.counterName = counterName;
        this.pool = pool;
    }

    public void stop() {
        isRunning = false;
    }

    public int getSoldCount() {
        return soldCount;
    }

    @Override
    public void run() {
        while (isRunning) {
            String ticket = pool.sellTicket();
            if (ticket != null) {
                soldCount++;
                System.out.println(counterName + " đã bán vé " + ticket);
            }
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

class TicketSupplier implements Runnable {
    private final TicketPool2 roomA;
    private final TicketPool2 roomB;
    private final int supplyCount;
    private final int interval;
    private final int rounds;

    public TicketSupplier(TicketPool2 roomA, TicketPool2 roomB, int supplyCount, int interval, int rounds) {
        this.roomA = roomA;
        this.roomB = roomB;
        this.supplyCount = supplyCount;
        this.interval = interval;
        this.rounds = rounds;
    }

    @Override
    public void run() {
        for (int i = 0; i < rounds; i++) {
            try {
                Thread.sleep(interval);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            roomA.addTickets(supplyCount);
            roomB.addTickets(supplyCount);
            System.out.println("Nhà cung cấp: Đã thêm " + supplyCount + " vé vào phòng A");
            System.out.println("Nhà cung cấp: Đã thêm " + supplyCount + " vé vào phòng B");
        }
    }
}

public class Bai3 {
    public static void main(String[] args) {
        TicketPool2 roomA = new TicketPool2("A", 10);
        TicketPool2 roomB = new TicketPool2("B", 10);

        BookingCounter2 counter1 = new BookingCounter2("Quầy 1", roomA);
        BookingCounter2 counter2 = new BookingCounter2("Quầy 2", roomB);

        Thread t1 = new Thread(counter1);
        Thread t2 = new Thread(counter2);

        TicketSupplier supplier = new TicketSupplier(roomA, roomB, 3, 3000, 2);
        Thread tSupplier = new Thread(supplier);

        t1.start();
        t2.start();
        tSupplier.start();

        try {
            tSupplier.join();
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        counter1.stop();
        counter2.stop();

        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Kết thúc chương trình");
        System.out.println("Quầy 1 bán được: " + counter1.getSoldCount() + " vé");
        System.out.println("Quầy 2 bán được: " + counter2.getSoldCount() + " vé");
        System.out.println("Vé còn lại phòng A: " + roomA.getRemainingTickets());
        System.out.println("Vé còn lại phòng B: " + roomB.getRemainingTickets());
    }
}