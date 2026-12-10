// Класс Фильм (сеанс в кинотеатре) — демонстрирует инкапсуляцию, перегрузку конструкторов и работу с массивом мест
public class Movie implements Printable {
    public static final int SEATS_PER_ROW = 10; // Каждые 10 мест образуют один ряд

    private int id;
    private String title;
    private String genre;
    private String time;
    private double basePrice;
    private boolean[] seats; // false - место свободно, true - место занято

    // Основной конструктор
    public Movie(int id, String title, String genre, String time, double basePrice, int seatsCount) {
        setId(id);
        setTitle(title);
        setGenre(genre);
        setTime(time);
        setBasePrice(basePrice);

        if (seatsCount > 0 && seatsCount <= 100) {
            this.seats = new boolean[seatsCount];
        } else {
            this.seats = new boolean[20]; // По умолчанию 20 мест (2 ряда по 10)
        }
    }

    // Перегруженный конструктор (Полиморфизм) — создает зал на 20 мест (2 ряда по 10)
    public Movie(int id, String title, String genre, String time, double basePrice) {
        this(id, title, genre, time, basePrice, 20);
    }

    // Геттеры и сеттеры с проверкой данных через if (Инкапсуляция)
    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id > 0) {
            this.id = id;
        } else {
            System.out.println("Ошибка: ID фильма должен быть больше 0. Установлено значение 1.");
            this.id = 1;
        }
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title != null && !title.trim().isEmpty()) {
            this.title = title.trim();
        } else {
            System.out.println("Ошибка: название фильма не может быть пустым.");
            if (this.title == null) {
                this.title = "Без названия";
            }
        }
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        if (genre != null && !genre.trim().isEmpty()) {
            this.genre = genre.trim();
        } else {
            System.out.println("Ошибка: жанр не может быть пустым.");
            if (this.genre == null) {
                this.genre = "Не указан";
            }
        }
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        if (time != null && !time.trim().isEmpty()) {
            this.time = time.trim();
        } else {
            if (this.time == null) {
                this.time = "18:00";
            }
        }
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        if (basePrice > 0) {
            this.basePrice = basePrice;
        } else {
            System.out.println("Ошибка: цена билета должна быть положительной. Установлено 1500.");
            if (this.basePrice <= 0) {
                this.basePrice = 1500;
            }
        }
    }

    public int getTotalSeats() {
        return seats.length;
    }

    // Подсчет количества свободных мест через цикл for
    public int getAvailableSeatsCount() {
        int freeCount = 0;
        for (int i = 0; i < seats.length; i++) {
            if (!seats[i]) {
                freeCount++;
            }
        }
        return freeCount;
    }

    // Проверка корректности номера места (нумерация для пользователя с 1 до seats.length)
    public boolean isValidSeatNumber(int seatNumber) {
        return seatNumber >= 1 && seatNumber <= seats.length;
    }

    // Проверка, занято ли место
    public boolean isSeatTaken(int seatNumber) {
        if (!isValidSeatNumber(seatNumber)) {
            return true;
        }
        return seats[seatNumber - 1];
    }

    // Бронирование места
    public boolean bookSeat(int seatNumber) {
        if (!isValidSeatNumber(seatNumber)) {
            System.out.println("Ошибка: места с номером " + seatNumber + " не существует (доступны 1-" + seats.length + ").");
            return false;
        }
        if (seats[seatNumber - 1]) {
            System.out.println("Ошибка: место №" + seatNumber + " уже занято!");
            return false;
        }
        seats[seatNumber - 1] = true;
        return true;
    }

    // Освобождение места (при отмене билета)
    public void freeSeat(int seatNumber) {
        if (isValidSeatNumber(seatNumber)) {
            seats[seatNumber - 1] = false;
        }
    }

    // Вычисление номера ряда по номеру места (каждые 10 мест — новый ряд)
    public static int getRowBySeat(int seatNumber) {
        return ((seatNumber - 1) / SEATS_PER_ROW) + 1;
    }

    // Вывод схемы зала с разбивкой по рядам (по 10 мест в ряду)
    public void printSeatsMap() {
        System.out.println("Схема мест в зале ([номер] - свободно, [ X ] - занято):");
        System.out.println("                     ---------- ЭКРАН ----------");
        for (int i = 0; i < seats.length; i++) {
            // Каждые 10 мест начинаем новый ряд
            if (i % SEATS_PER_ROW == 0) {
                if (i > 0) {
                    System.out.println();
                }
                int rowNumber = (i / SEATS_PER_ROW) + 1;
                if (rowNumber < 10) {
                    System.out.print("Ряд " + rowNumber + ":  ");
                } else {
                    System.out.print("Ряд " + rowNumber + ": ");
                }
            }

            int seatNum = i + 1;
            if (seats[i]) {
                System.out.print("[ X ] ");
            } else if (seatNum < 10) {
                System.out.print("[ " + seatNum + " ] ");
            } else if (seatNum < 100) {
                System.out.print("[" + seatNum + " ] ");
            } else {
                System.out.print("[" + seatNum + "] ");
            }
        }
        System.out.println();
    }

    @Override
    public void printInfo() {
        System.out.println("ID: " + id + " | \"" + title + "\" (" + genre + ") | Сеанс: " + time
                + " | Базовая цена: " + basePrice
                + " | Свободно мест: " + getAvailableSeatsCount() + "/" + seats.length);
    }
}
