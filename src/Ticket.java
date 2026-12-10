// Абстрактный класс Билет (Абстракция + родительский класс для Наследования)
public abstract class Ticket implements Printable {
    private int id;
    private Movie movie;
    private String customerName;
    private int seatNumber;
    private String status; // "BOOKED" (забронирован) или "PAID" (оплачен)

    public Ticket(int id, Movie movie, String customerName, int seatNumber, String status) {
        setId(id);
        setMovie(movie);
        setCustomerName(customerName);
        setSeatNumber(seatNumber);
        setStatus(status);
    }

    // Абстрактные методы, которые обязан реализовать каждый дочерний класс (Полиморфизм)
    public abstract double calculateFinalPrice();

    public abstract String getTicketType();

    // Геттеры и сеттеры с проверкой через if
    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id > 0) {
            this.id = id;
        } else {
            this.id = 1;
        }
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        if (movie != null) {
            this.movie = movie;
        } else {
            System.out.println("Ошибка: фильм для билета не может быть null.");
        }
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        if (customerName != null && !customerName.trim().isEmpty()) {
            this.customerName = customerName.trim();
        } else {
            this.customerName = "Гость";
        }
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(int seatNumber) {
        if (seatNumber > 0) {
            this.seatNumber = seatNumber;
        } else {
            System.out.println("Ошибка: номер места должен быть положительным.");
            this.seatNumber = 1;
        }
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if ("BOOKED".equalsIgnoreCase(status) || "PAID".equalsIgnoreCase(status)) {
            this.status = status.toUpperCase();
        } else {
            System.out.println("Ошибка: некорректный статус билета. Установлен статус BOOKED.");
            this.status = "BOOKED";
        }
    }

    @Override
    public void printInfo() {
        String movieTitle = (movie != null) ? movie.getTitle() : "Неизвестно";
        String movieTime = (movie != null) ? movie.getTime() : "-";
        String statusRus = "PAID".equals(status) ? "ОПЛАЧЕН (PAID)" : "БРОНЬ (BOOKED)";
        int rowNumber = Movie.getRowBySeat(seatNumber);
        System.out.println("Билет #" + id
                + " | Тип: " + getTicketType()
                + " | Фильм: \"" + movieTitle + "\" (" + movieTime + ")"
                + " | Ряд: " + rowNumber + ", Место: " + seatNumber
                + " | Покупатель: " + customerName
                + " | Итоговая цена: " + calculateFinalPrice()
                + " | Статус: " + statusRus);
    }
}
