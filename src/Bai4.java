import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class Ticket4 {
    private String ticketId;
    private String roomName;
    private boolean isSold;

    public Ticket4(String ticketId, String roomName) {
        this.ticketId = ticketId;
        this.roomName = roomName;
        this.isSold = false;
    }

    public String getTicketId() {
        return ticketId;
    }

    public boolean isSold() {
        return isSold;
    }

    public void setSold(boolean sold) {
        this.isSold = sold;
    }
}

class TicketPool4 {
    private String roomName;
    private List<Ticket4> tickets;

    public TicketPool4(String roomName, int count) {
        this.roomName = roomName;
        this.tickets = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            tickets.add(new Ticket4(roomName + "-" + String.format("%03d", i), roomName));
        }
    }

    public synchronized Ticket4 sellTicket() {
        for (Ticket4 ticket : tickets) {
            if (!ticket.isSold()) {
                ticket.setSold(true);
                return ticket;
            }
        }
        return null;
    }

    public synchronized boolean hasTickets() {
        for (Ticket4 ticket : tickets) {
            if (!ticket.isSold()) {
                return true;
            }
        }
        return false;
    }

    public synchronized int getRemainingTickets() {
        int count = 0;
        for (Ticket4 t : tickets) {
            if (!t.isSold()) {
                count++;
            }
        }
        return count;
    }
}

class BookingCounter4 implements Runnable {
    private String counterName;
    private TicketPool4 roomA;
    private TicketPool4 roomB;
    private int soldCount;
    private Random random;

    public BookingCounter4(String counterName, TicketPool4 roomA, TicketPool4 roomB) {
        this.counterName = counterName;
        this.roomA = roomA;
        this.roomB = roomB;
        this.soldCount = 0;
        this.random = new Random();
    }

    public int getSoldCount() {
        return soldCount;
    }

    @Override
    public void run() {
        while (roomA.hasTickets() || roomB.hasTickets()) {
            boolean chooseRoomA = random.nextBoolean();
            TicketPool4 chosenPool = chooseRoomA ? roomA : roomB;
            TicketPool4 otherPool = chooseRoomA ? roomB : roomA;

            Ticket4 ticket = chosenPool.sellTicket();

            if (ticket == null) {
                ticket = otherPool.sellTicket();
            }

            if (ticket != null) {
                soldCount++;
                System.out.println(counterName + " đã bán vé " + ticket.getTicketId());
            }

            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

public class Bai4 {
    public static void main(String[] args) {
        TicketPool4 roomA = new TicketPool4("A", 10);
        TicketPool4 roomB = new TicketPool4("B", 10);

        BookingCounter4 counter1 = new BookingCounter4("Quầy 1", roomA, roomB);
        BookingCounter4 counter2 = new BookingCounter4("Quầy 2", roomA, roomB);

        Thread t1 = new Thread(counter1);
        Thread t2 = new Thread(counter2);

        t1.start();
        t2.start();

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