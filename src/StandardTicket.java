// Дочерний класс Стандартный билет (Наследование через extends и super + Полиморфизм через @Override)
public class StandardTicket extends Ticket {
    private boolean studentDiscount; // Студенческая скидка 20%

    // Основной конструктор
    public StandardTicket(int id, Movie movie, String customerName, int seatNumber, String status, boolean studentDiscount) {
        super(id, movie, customerName, seatNumber, status);
        this.studentDiscount = studentDiscount;
    }

    // Перегруженный конструктор (без скидки по умолчанию)
    public StandardTicket(int id, Movie movie, String customerName, int seatNumber, String status) {
        this(id, movie, customerName, seatNumber, status, false);
    }

    public boolean hasStudentDiscount() {
        return studentDiscount;
    }

    public void setStudentDiscount(boolean studentDiscount) {
        this.studentDiscount = studentDiscount;
    }

    @Override
    public double calculateFinalPrice() {
        if (getMovie() == null) {
            return 0;
        }
        double base = getMovie().getBasePrice();
        if (studentDiscount) {
            return base * 0.8; // Скидка 20% для студентов
        }
        return base;
    }

    @Override
    public String getTicketType() {
        if (studentDiscount) {
            return "Стандарт (Студенческий -20%)";
        }
        return "Стандарт";
    }
}
