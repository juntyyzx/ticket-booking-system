// Дочерний класс VIP-билет (Наследование через extends и super + Полиморфизм через @Override)
public class VipTicket extends Ticket {
    private static final double VIP_MULTIPLIER = 1.5; // Наценка +50% за VIP-кресло
    private static final double POPCORN_PRICE = 800.0; // Стоимость комбо-набора (попкорн + напиток)

    private boolean includesPopcorn;

    // Основной конструктор
    public VipTicket(int id, Movie movie, String customerName, int seatNumber, String status, boolean includesPopcorn) {
        super(id, movie, customerName, seatNumber, status);
        this.includesPopcorn = includesPopcorn;
    }

    // Перегруженный конструктор (VIP без попкорна по умолчанию)
    public VipTicket(int id, Movie movie, String customerName, int seatNumber, String status) {
        this(id, movie, customerName, seatNumber, status, false);
    }

    public boolean isIncludesPopcorn() {
        return includesPopcorn;
    }

    public void setIncludesPopcorn(boolean includesPopcorn) {
        this.includesPopcorn = includesPopcorn;
    }

    @Override
    public double calculateFinalPrice() {
        if (getMovie() == null) {
            return 0;
        }
        double price = getMovie().getBasePrice() * VIP_MULTIPLIER;
        if (includesPopcorn) {
            price += POPCORN_PRICE;
        }
        return price;
    }

    @Override
    public String getTicketType() {
        if (includesPopcorn) {
            return "VIP (+ попкорн)";
        }
        return "VIP";
    }
}
