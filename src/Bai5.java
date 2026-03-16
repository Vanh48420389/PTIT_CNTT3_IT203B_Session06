import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class Ticket5 {
    private String ticketId;
    private String roomName;
    private boolean isVIP;
    private boolean isSold;
    private boolean isHeld;
    private long holdExpiryTime;

    public Ticket5(String ticketId, String roomName, boolean isVIP) {
        this.ticketId = ticketId;
        this.roomName = roomName;
        this.isVIP = isVIP;
        this.isSold = false;
        this.isHeld = false;
        this.holdExpiryTime = 0;
    }

    public String getTicketId() { return ticketId; }
    public boolean isVIP() { return isVIP; }
    public boolean isSold() { return isSold; }
    public void setSold(boolean sold) { isSold = sold; }
    public boolean isHeld() { return isHeld; }
    public void setHeld(boolean held) { isHeld = held; }
    public long getHoldExpiryTime() { return holdExpiryTime; }
    public void setHoldExpiryTime(long holdExpiryTime) { this.holdExpiryTime = holdExpiryTime; }
}

class TicketPool5 {
    private String roomName;
    private List<Ticket5> tickets;

    public TicketPool5(String roomName, int totalTickets, int vipCount) {
        this.roomName = roomName;
        this.tickets = new ArrayList<>();
        for (int i = 1; i <= totalTickets; i++) {
            boolean isVIP = i <= vipCount;
            tickets.add(new Ticket5(roomName + "-" + String.format("%03d", i), roomName, isVIP));
        }
    }

    public synchronized Ticket5 holdTicket(String counterName, boolean requestVIP) {
        for (Ticket5 t : tickets) {
            if (!t.isSold() && !t.isHeld()) {
                if (requestVIP && !t.isVIP()) continue;

                t.setHeld(true);
                t.setHoldExpiryTime(System.currentTimeMillis() + 5000);
                String type = t.isVIP() ? "(VIP)" : "(Thường)";
                System.out.println(counterName + ": Đã giữ vé " + t.getTicketId() + " " + type + ". Vui lòng thanh toán trong 5s");
                return t;
            }
        }
        return null;
    }

    public synchronized boolean sellHeldTicket(String counterName, Ticket5 t) {
        if (t != null && t.isHeld() && !t.isSold() && System.currentTimeMillis() <= t.getHoldExpiryTime()) {
            t.setSold(true);
            t.setHeld(false);
            System.out.println(counterName + ": Thanh toán thành công vé " + t.getTicketId());
            return true;
        } else {
            System.out.println(counterName + ": Thanh toán thất bại vé " + (t != null ? t.getTicketId() : "") + " (Do đã quá hạn giữ chỗ)");
            return false;
        }
    }

    public synchronized void releaseExpiredTickets() {
        long now = System.currentTimeMillis();
        for (Ticket5 t : tickets) {
            if (t.isHeld() && !t.isSold() && now > t.getHoldExpiryTime()) {
                t.setHeld(false);
                t.setHoldExpiryTime(0);
                System.out.println("TimeoutManager: Vé " + t.getTicketId() + " hết hạn giữ, đã trả lại kho");
            }
        }
    }
}

class TimeoutManager5 implements Runnable {
    private List<TicketPool5> pools;

    public TimeoutManager5(List<TicketPool5> pools) {
        this.pools = pools;
    }

    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                break;
            }
            for (TicketPool5 pool : pools) {
                pool.releaseExpiredTickets();
            }
        }
    }
}

class BookingCounter5 implements Runnable {
    private String counterName;
    private List<TicketPool5> pools;
    private Random random;

    public BookingCounter5(String counterName, List<TicketPool5> pools) {
        this.counterName = counterName;
        this.pools = pools;
        this.random = new Random();
    }

    @Override
    public void run() {
        for (int i = 0; i < 3; i++) {
            TicketPool5 pool = pools.get(random.nextInt(pools.size()));
            boolean wantVIP = random.nextBoolean();

            Ticket5 ticket = pool.holdTicket(counterName, wantVIP);

            if (ticket != null) {
                try {
                    int thinkTime = random.nextBoolean() ? 3000 : 7000;
                    Thread.sleep(thinkTime);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                pool.sellHeldTicket(counterName, ticket);
            } else {
                System.out.println(counterName + ": Hết loại vé yêu cầu, đang chờ khách khác hủy...");
            }

            try { Thread.sleep(1500); } catch (InterruptedException e) {}
        }
    }
}

public class Bai5 {
    public static void main(String[] args) {
        System.out.println("=== HỆ THỐNG ĐẶT VÉ ONLINE BẮT ĐẦU ===");

        TicketPool5 roomA = new TicketPool5("A", 5, 2);
        TicketPool5 roomB = new TicketPool5("B", 5, 2);
        TicketPool5 roomC = new TicketPool5("C", 5, 2);

        List<TicketPool5> allPools = new ArrayList<>();
        allPools.add(roomA);
        allPools.add(roomB);
        allPools.add(roomC);

        Thread timeoutThread = new Thread(new TimeoutManager5(allPools));
        timeoutThread.setDaemon(true);
        timeoutThread.start();

        List<Thread> counterThreads = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Thread t = new Thread(new BookingCounter5("Quầy " + i, allPools));
            counterThreads.add(t);
            t.start();
        }

        for (Thread t : counterThreads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println("=== KẾT THÚC BÁN VÉ ===");
    }
}