// Главный класс бизнес-логики кинотеатра — работа с массивами объектов вручную (добавление, поиск, фильтрация, удаление)
public class BookingSystem {
    private Movie[] movies;
    private int movieCount;

    // Полиморфизм: в массиве родительского типа Ticket[] хранятся объекты StandardTicket и VipTicket
    private Ticket[] tickets;
    private int ticketCount;

    private Customer customer;
    private int nextMovieId;
    private int nextTicketId;

    public BookingSystem(Customer customer) {
        this.movies = new Movie[20];  // Максимум 20 фильмов в афише
        this.movieCount = 0;
        this.tickets = new Ticket[50]; // Максимум 50 билетов в системе
        this.ticketCount = 0;
        this.customer = (customer != null) ? customer : new Customer("Гость", 0);
        this.nextMovieId = 1;
        this.nextTicketId = 1;
    }

    public Customer getCustomer() {
        return customer;
    }

    public int getMovieCount() {
        return movieCount;
    }

    public int getTicketCount() {
        return ticketCount;
    }

    // ==================== РАБОТА С МАССИВОМ ФИЛЬМОВ ====================

    // 1. Добавление фильма в массив вручную
    public boolean addMovie(String title, String genre, String time, double basePrice, int seatsCount) {
        if (movieCount >= movies.length) {
            System.out.println("Ошибка: массив фильмов переполнен (максимум " + movies.length + ")!");
            return false;
        }
        if (title == null || title.trim().isEmpty()) {
            System.out.println("Ошибка: название фильма не может быть пустым!");
            return false;
        }
        if (basePrice <= 0) {
            System.out.println("Ошибка: базовая цена должна быть больше 0!");
            return false;
        }
        if (seatsCount <= 0 || seatsCount > 100) {
            System.out.println("Ошибка: количество мест в зале должно быть от 1 до 100!");
            return false;
        }

        Movie newMovie = new Movie(nextMovieId++, title, genre, time, basePrice, seatsCount);
        movies[movieCount] = newMovie;
        movieCount++;
        return true;
    }

    // Перегруженный метод добавления фильма (стандартный зал на 20 мест — 2 ряда по 10)
    public boolean addMovie(String title, String genre, String time, double basePrice) {
        return addMovie(title, genre, time, basePrice, 20);
    }

    // Вывод всей афиши
    public void printAllMovies() {
        if (movieCount == 0) {
            System.out.println("Афиша пока пуста.");
            return;
        }
        System.out.println("\n--- ТЕКУЩАЯ АФИША КИНОТЕАТРА ---");
        for (int i = 0; i < movieCount; i++) {
            movies[i].printInfo();
        }
    }

    // 2. Поиск фильма по ID
    public Movie findMovieById(int id) {
        for (int i = 0; i < movieCount; i++) {
            if (movies[i].getId() == id) {
                return movies[i];
            }
        }
        return null;
    }

    // Перегруженный метод поиска №1: поиск фильмов по названию или жанру (Полиморфизм)
    public void searchMovies(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Ошибка: строка для поиска не может быть пустой.");
            return;
        }
        String query = keyword.trim().toLowerCase();
        boolean found = false;

        System.out.println("\nРезультаты поиска по запросу \"" + keyword.trim() + "\":");
        for (int i = 0; i < movieCount; i++) {
            String titleLower = movies[i].getTitle().toLowerCase();
            String genreLower = movies[i].getGenre().toLowerCase();
            if (titleLower.contains(query) || genreLower.contains(query)) {
                movies[i].printInfo();
                found = true;
            }
        }

        if (!found) {
            System.out.println("Фильмы по вашему запросу не найдены.");
        }
    }

    // Перегруженный метод поиска №2: фильтрация фильмов по максимальной цене (Полиморфизм)
    public void searchMovies(double maxPrice) {
        if (maxPrice <= 0) {
            System.out.println("Ошибка: максимальная цена должна быть больше 0!");
            return;
        }
        boolean found = false;

        System.out.println("\nФильмы с базовой ценой до " + maxPrice + ":");
        for (int i = 0; i < movieCount; i++) {
            if (movies[i].getBasePrice() <= maxPrice) {
                movies[i].printInfo();
                found = true;
            }
        }

        if (!found) {
            System.out.println("Фильмов в данной ценовой категории не найдено.");
        }
    }

    // Удаление фильма из массива по ID со сдвигом элементов влево
    public boolean removeMovie(int movieId) {
        int index = -1;
        for (int i = 0; i < movieCount; i++) {
            if (movies[i].getId() == movieId) {
                index = i;
                break;
            }
        }

        if (index == -1) {
            System.out.println("Ошибка: фильм с ID " + movieId + " не найден.");
            return false;
        }

        // Проверяем, нет ли купленных или забронированных билетов на этот сеанс
        for (int i = 0; i < ticketCount; i++) {
            if (tickets[i].getMovie().getId() == movieId) {
                System.out.println("Ошибка: нельзя удалить фильм, так как на него есть активные билеты! Сначала отмените билеты.");
                return false;
            }
        }

        String deletedTitle = movies[index].getTitle();

        // Сдвиг элементов массива влево вручную
        for (int i = index; i < movieCount - 1; i++) {
            movies[i] = movies[i + 1];
        }
        movies[movieCount - 1] = null;
        movieCount--;

        System.out.println("Фильм \"" + deletedTitle + "\" (ID " + movieId + ") успешно удален из афиши.");
        return true;
    }

    // ==================== РАБОТА С БИЛЕТАМИ И БИЗНЕС-ЛОГИКА ====================

    // Покупка или бронирование билета
    // ticketTypeChoice: 1 - Стандарт, 2 - VIP
    // extraOption: для Стандарт - студенческая скидка (-20%), для VIP - комбо с попкорном (+800)
    // payNow: true - сразу купить (списать с баланса), false - только забронировать место
    public boolean createTicket(int movieId, int seatNumber, int ticketTypeChoice, boolean extraOption, boolean payNow) {
        if (ticketCount >= tickets.length) {
            System.out.println("Ошибка: база билетов переполнена (максимум " + tickets.length + ")!");
            return false;
        }

        Movie movie = findMovieById(movieId);
        if (movie == null) {
            System.out.println("Ошибка: фильм с ID " + movieId + " не найден!");
            return false;
        }

        if (!movie.isValidSeatNumber(seatNumber)) {
            System.out.println("Ошибка: некорректный номер места! В зале места с 1 по " + movie.getTotalSeats() + ".");
            return false;
        }

        if (movie.isSeatTaken(seatNumber)) {
            System.out.println("Ошибка: место №" + seatNumber + " на фильм \"" + movie.getTitle() + "\" уже занято!");
            return false;
        }

        if (ticketTypeChoice != 1 && ticketTypeChoice != 2) {
            System.out.println("Ошибка: неверный тип билета (выберите 1 - Стандарт или 2 - VIP).");
            return false;
        }

        String initialStatus = payNow ? "PAID" : "BOOKED";
        Ticket newTicket;

        // Создаем нужный дочерний объект и кладем в переменную родительского типа Ticket
        if (ticketTypeChoice == 1) {
            newTicket = new StandardTicket(nextTicketId, movie, customer.getName(), seatNumber, initialStatus, extraOption);
        } else {
            newTicket = new VipTicket(nextTicketId, movie, customer.getName(), seatNumber, initialStatus, extraOption);
        }

        // Полиморфный расчет итоговой цены
        double finalPrice = newTicket.calculateFinalPrice();

        // Если выбрана мгновенная покупка — проверяем и списываем баланс
        if (payNow) {
            if (!customer.withdraw(finalPrice)) {
                System.out.println("Покупка отменена: пополните баланс или используйте бронирование.");
                return false;
            }
        }

        // Занимаем место в зале и добавляем билет в массив
        movie.bookSeat(seatNumber);
        tickets[ticketCount] = newTicket;
        ticketCount++;
        nextTicketId++;

        if (payNow) {
            System.out.println("Билет успешно оплачен! Списано: " + finalPrice + ". Остаток на балансе: " + customer.getBalance());
        } else {
            System.out.println("Место успешно забронировано! К оплате позже: " + finalPrice);
        }
        newTicket.printInfo();
        return true;
    }

    // Поиск билета по ID
    public Ticket findTicketById(int ticketId) {
        for (int i = 0; i < ticketCount; i++) {
            if (tickets[i].getId() == ticketId) {
                return tickets[i];
            }
        }
        return null;
    }

    // Оплата ранее забронированного билета по его ID
    public boolean payBookedTicket(int ticketId) {
        Ticket ticket = findTicketById(ticketId);
        if (ticket == null) {
            System.out.println("Ошибка: билет с ID " + ticketId + " не найден.");
            return false;
        }

        if ("PAID".equals(ticket.getStatus())) {
            System.out.println("Информация: билет #" + ticketId + " уже оплачен!");
            return false;
        }

        double price = ticket.calculateFinalPrice();
        if (!customer.withdraw(price)) {
            System.out.println("Не удалось оплатить бронь #" + ticketId + ".");
            return false;
        }

        ticket.setStatus("PAID");
        System.out.println("Бронь #" + ticketId + " успешно оплачена! Списано: " + price
                + ". Остаток на балансе: " + customer.getBalance());
        return true;
    }

    // Вывод всех билетов клиента с подсчетом общей суммы
    public void printAllTickets() {
        if (ticketCount == 0) {
            System.out.println("У вас пока нет купленных или забронированных билетов.");
            return;
        }

        double paidSum = 0;
        double bookedSum = 0;

        System.out.println("\n--- СПИСОК ВСЕХ БИЛЕТОВ ---");
        for (int i = 0; i < ticketCount; i++) {
            tickets[i].printInfo();
            if ("PAID".equals(tickets[i].getStatus())) {
                paidSum += tickets[i].calculateFinalPrice();
            } else {
                bookedSum += tickets[i].calculateFinalPrice();
            }
        }
        System.out.println("Итого оплачено на сумму: " + paidSum + " | Ожидает оплаты (бронь): " + bookedSum);
    }

    // Фильтрация билетов по статусу ("PAID" или "BOOKED")
    public void filterTicketsByStatus(String status) {
        if (!"PAID".equalsIgnoreCase(status) && !"BOOKED".equalsIgnoreCase(status)) {
            System.out.println("Ошибка: допустимые статусы для фильтрации — PAID или BOOKED.");
            return;
        }

        String target = status.toUpperCase();
        boolean found = false;
        double total = 0;

        System.out.println("\n--- БИЛЕТЫ СО СТАТУСОМ " + target + " ---");
        for (int i = 0; i < ticketCount; i++) {
            if (tickets[i].getStatus().equals(target)) {
                tickets[i].printInfo();
                total += tickets[i].calculateFinalPrice();
                found = true;
            }
        }

        if (!found) {
            System.out.println("Билетов со статусом " + target + " не найдено.");
        } else {
            System.out.println("Общая сумма выбранных билетов: " + total);
        }
    }

    // Фильтрация билетов по максимальной итоговой цене
    public void filterTicketsByMaxPrice(double maxPrice) {
        if (maxPrice <= 0) {
            System.out.println("Ошибка: цена для фильтрации должна быть больше 0!");
            return;
        }

        boolean found = false;
        System.out.println("\n--- БИЛЕТЫ СТОИМОСТЬЮ ДО " + maxPrice + " ---");
        for (int i = 0; i < ticketCount; i++) {
            if (tickets[i].calculateFinalPrice() <= maxPrice) {
                tickets[i].printInfo();
                found = true;
            }
        }

        if (!found) {
            System.out.println("Билетов стоимостью до " + maxPrice + " не найдено.");
        }
    }

    // Удаление (отмена/возврат) билета из массива по ID вручную со сдвигом элементов
    public boolean cancelTicket(int ticketId) {
        int index = -1;
        for (int i = 0; i < ticketCount; i++) {
            if (tickets[i].getId() == ticketId) {
                index = i;
                break;
            }
        }

        if (index == -1) {
            System.out.println("Ошибка: билет с ID " + ticketId + " не найден!");
            return false;
        }

        Ticket ticketToCancel = tickets[index];

        // 1. Освобождаем место в зале фильма
        if (ticketToCancel.getMovie() != null) {
            ticketToCancel.getMovie().freeSeat(ticketToCancel.getSeatNumber());
        }

        // 2. Если билет был оплачен — возвращаем деньги клиенту на баланс
        if ("PAID".equals(ticketToCancel.getStatus())) {
            double refund = ticketToCancel.calculateFinalPrice();
            System.out.println("Возврат средств за оплаченный билет #" + ticketId + ": +" + refund);
            customer.deposit(refund);
        } else {
            System.out.println("Бронь билета #" + ticketId + " отменена.");
        }

        // 3. Удаление элемента из массива вручную со сдвигом остальных элементов влево
        for (int i = index; i < ticketCount - 1; i++) {
            tickets[i] = tickets[i + 1];
        }
        tickets[ticketCount - 1] = null;
        ticketCount--;

        System.out.println("Место №" + ticketToCancel.getSeatNumber() + " снова свободно.");
        return true;
    }
}
