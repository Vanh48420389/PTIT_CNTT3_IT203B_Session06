import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

class Room6 {
    private String name;
    private int availableTickets;
    private int soldTickets;
    private long revenue;
    private final long ticketPrice = 250000;

    public Room6(String name, int availableTickets) {
        this.name = name;
        this.availableTickets = availableTickets;
        this.soldTickets = 0;
        this.revenue = 0;
    }

    public synchronized boolean sellTicket() {
        if (availableTickets > 0) {
            availableTickets--;
            soldTickets++;
            revenue += ticketPrice;
            return true;
        }
        return false;
    }

    public synchronized void addTickets(int count) {
        availableTickets += count;
    }

    public synchronized String getStats() {
        int total = availableTickets + soldTickets;
        return "Phòng " + name + ": Đã bán " + soldTickets + "/" + total + " vé";
    }

    public synchronized long getRevenue() {
        return revenue;
    }

    public String getName() {
        return name;
    }
}

class DeadlockDetector6 {
    public void check() {
        System.out.println("Đang quét deadlock...");
        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
        long[] deadlockedThreads = threadBean.findDeadlockedThreads();
        if (deadlockedThreads != null && deadlockedThreads.length > 0) {
            System.out.println("CẢNH BÁO: Phát hiện deadlock tại các thread ID: " + Arrays.toString(deadlockedThreads));
        } else {
            System.out.println("Không phát hiện deadlock.");
        }
    }
}

class CinemaManager6 {
    private List<Room6> rooms;
    private ExecutorService executor;
    private volatile boolean isRunning;
    private volatile boolean isPaused;
    private final Object pauseLock = new Object();
    private Random random = new Random();

    public CinemaManager6() {
        rooms = new ArrayList<>();
        isRunning = false;
        isPaused = false;
    }

    public void startSimulation(int numRooms, int ticketsPerRoom, int numCounters) {
        if (isRunning) {
            System.out.println("Hệ thống đang chạy rồi!");
            return;
        }

        rooms.clear();
        for (int i = 0; i < numRooms; i++) {
            rooms.add(new Room6((char) ('A' + i) + "", ticketsPerRoom));
        }

        isRunning = true;
        isPaused = false;
        executor = Executors.newFixedThreadPool(numCounters);

        System.out.println("Đã khởi tạo hệ thống với " + numRooms + " phòng, " + ticketsPerRoom + " vé/phòng, " + numCounters + " quầy");

        for (int i = 1; i <= numCounters; i++) {
            final int counterId = i;
            executor.execute(() -> {
                System.out.println("Quầy " + counterId + " bắt đầu bán vé...");
                while (isRunning) {
                    synchronized (pauseLock) {
                        while (isPaused) {
                            try {
                                pauseLock.wait();
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                return;
                            }
                        }
                    }
                    if (rooms.isEmpty()) continue;

                    Room6 targetRoom = rooms.get(random.nextInt(rooms.size()));
                    targetRoom.sellTicket();

                    try {
                        Thread.sleep(500 + random.nextInt(1500));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            });
        }
    }

    public void pauseSimulation() {
        if (!isRunning || isPaused) return;
        isPaused = true;
        System.out.println("Đã tạm dừng tất cả quầy bán vé.");
    }

    public void resumeSimulation() {
        if (!isRunning || !isPaused) return;
        synchronized (pauseLock) {
            isPaused = false;
            pauseLock.notifyAll();
        }
        System.out.println("Đã tiếp tục hoạt động.");
    }

    public void addTicketsToRoom(String roomName, int count) {
        for (Room6 room : rooms) {
            if (room.getName().equalsIgnoreCase(roomName)) {
                room.addTickets(count);
                System.out.println("Đã thêm " + count + " vé vào phòng " + room.getName());
                return;
            }
        }
        System.out.println("Không tìm thấy phòng " + roomName);
    }

    public void printStats() {
        if (!isRunning) {
            System.out.println("Hệ thống chưa chạy.");
            return;
        }
        System.out.println("=== THỐNG KÊ HIỆN TẠI ===");
        long totalRevenue = 0;
        for (Room6 room : rooms) {
            System.out.println(room.getStats());
            totalRevenue += room.getRevenue();
        }
        System.out.printf("Tổng doanh thu: %,d VNĐ\n", totalRevenue);
    }

    public void stopSimulation() {
        isRunning = false;
        if (executor != null) {
            executor.shutdownNow();
        }
        System.out.println("Đang dừng hệ thống...");
    }
}

public class Bai6 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        CinemaManager6 manager = new CinemaManager6();
        DeadlockDetector6 detector = new DeadlockDetector6();

        while (true) {
            System.out.println("\n--- MENU MÔ PHỎNG RẠP CHIẾU PHIM ---");
            System.out.println("1. Bắt đầu mô phỏng");
            System.out.println("2. Tạm dừng mô phỏng");
            System.out.println("3. Tiếp tục mô phỏng");
            System.out.println("4. Thêm vé vào phòng");
            System.out.println("5. Xem thống kê");
            System.out.println("6. Phát hiện deadlock");
            System.out.println("7. Thoát");
            System.out.print("Chọn chức năng: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.print("Nhập số phòng: ");
                    int numRooms = Integer.parseInt(scanner.nextLine());
                    System.out.print("Nhập số vé/phòng: ");
                    int ticketsPerRoom = Integer.parseInt(scanner.nextLine());
                    System.out.print("Nhập số quầy: ");
                    int numCounters = Integer.parseInt(scanner.nextLine());
                    manager.startSimulation(numRooms, ticketsPerRoom, numCounters);
                    break;
                case "2":
                    manager.pauseSimulation();
                    break;
                case "3":
                    manager.resumeSimulation();
                    break;
                case "4":
                    System.out.print("Nhập tên phòng (vd: A, B): ");
                    String roomName = scanner.nextLine();
                    System.out.print("Nhập số lượng vé thêm: ");
                    int count = Integer.parseInt(scanner.nextLine());
                    manager.addTicketsToRoom(roomName, count);
                    break;
                case "5":
                    manager.printStats();
                    break;
                case "6":
                    detector.check();
                    break;
                case "7":
                    manager.stopSimulation();
                    System.out.println("Kết thúc chương trình.");
                    scanner.close();
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }
}