import java.util.Scanner;

// Точка входа в программу — консольное меню (логика разделена на аккуратные вспомогательные методы)
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("==================================================");
        System.out.println("   ДОБРО ПОЖАЛОВАТЬ В MOVIE TICKET BOOKING SYSTEM ");
        System.out.println("==================================================");

        System.out.print("Введите ваше имя (или нажмите Enter для имени 'Гость'): ");
        String userName = scanner.hasNextLine() ? scanner.nextLine().trim() : "Гость";
        if (userName.isEmpty()) {
            userName = "Гость";
        }

        double initialBalance = readDouble(scanner, "Введите ваш начальный баланс (например, 5000): ");
        if (initialBalance < 0) {
            System.out.println("Отрицательный баланс недопустим, установлен баланс 0.");
            initialBalance = 0;
        }

        Customer customer = new Customer(userName, initialBalance);
        BookingSystem system = new BookingSystem(customer);
        seedInitialMovies(system);

        boolean running = true;
        while (running) {
            printMenu(customer);
            int choice = readInt(scanner, "Выберите пункт меню: ");

            switch (choice) {
                case 1:
                    system.printAllMovies();
                    break;
                case 2:
                    handleMovieSearchAndSeats(scanner, system);
                    break;
                case 3:
                    handleTicketOrder(scanner, system, true); // Покупка сразу
                    break;
                case 4:
                    handleTicketOrder(scanner, system, false); // Бронирование без оплаты
                    break;
                case 5:
                    int payId = readInt(scanner, "Введите ID забронированного билета для оплаты: ");
                    system.payBookedTicket(payId);
                    break;
                case 6:
                    handleTicketsMenu(scanner, system);
                    break;
                case 7:
                    int cancelId = readInt(scanner, "Введите ID билета для отмены / возврата: ");
                    system.cancelTicket(cancelId);
                    break;
                case 8:
                    customer.printInfo();
                    double amount = readDouble(scanner, "Введите сумму для пополнения баланса: ");
                    customer.deposit(amount);
                    break;
                case 9:
                    handleManageMovies(scanner, system);
                    break;
                case 0:
                    System.out.println("Спасибо за использование системы кинотеатра! До свидания!");
                    running = false;
                    break;
                default:
                    System.out.println("Ошибка: неизвестный пункт меню. Выберите число от 0 до 9.");
                    break;
            }
        }

        scanner.close();
    }

    // Заполнение стартовой афиши кинотеатра (залы с разным количеством рядов по 10 мест)
    private static void seedInitialMovies(BookingSystem system) {
        system.addMovie("Интерстеллар", "Фантастика", "18:00", 2000.0, 30);      // 3 ряда по 10 мест
        system.addMovie("Дюна: Часть вторая", "Фантастика", "20:30", 2500.0, 30); // 3 ряда по 10 мест
        system.addMovie("Головоломка 2", "Мультфильм", "15:00", 1500.0, 20);      // 2 ряда по 10 мест
        system.addMovie("Оппенгеймер", "Драма", "21:00", 2200.0);                 // Перегруженный метод (20 мест = 2 ряда)
    }

    // Вывод главного меню
    private static void printMenu(Customer customer) {
        System.out.println("\n==================== ГЛАВНОЕ МЕНЮ ====================");
        System.out.println("Пользователь: " + customer.getName() + " | Баланс: " + customer.getBalance());
        System.out.println("------------------------------------------------------");
        System.out.println("1. Показать афишу фильмов");
        System.out.println("2. Поиск / фильтрация фильмов и просмотр схемы зала");
        System.out.println("3. Купить билет (списание с баланса)");
        System.out.println("4. Забронировать билет (оплата позже)");
        System.out.println("5. Оплатить забронированный билет по ID");
        System.out.println("6. Мои билеты (все / поиск по ID / фильтр по статусу и цене)");
        System.out.println("7. Отменить бронь / вернуть билет по ID");
        System.out.println("8. Пополнить баланс");
        System.out.println("9. Управление афишей (добавить / удалить фильм)");
        System.out.println("0. Выход");
        System.out.println("======================================================");
    }

    // Подменю поиска фильмов и просмотра мест
    private static void handleMovieSearchAndSeats(Scanner scanner, BookingSystem system) {
        System.out.println("\n--- ПОИСК И ФИЛЬТРАЦИЯ ФИЛЬМОВ ---");
        System.out.println("1. Поиск по названию или жанру");
        System.out.println("2. Фильтр по максимальной базовой цене");
        System.out.println("3. Посмотреть схему свободных мест фильма по ID");
        int subChoice = readInt(scanner, "Ваш выбор: ");

        if (subChoice == 1) {
            System.out.print("Введите название или жанр: ");
            String keyword = scanner.hasNextLine() ? scanner.nextLine() : "";
            system.searchMovies(keyword); // Перегруженный метод №1 (String)
        } else if (subChoice == 2) {
            double maxPrice = readDouble(scanner, "Введите максимальную цену билета: ");
            system.searchMovies(maxPrice); // Перегруженный метод №2 (double)
        } else if (subChoice == 3) {
            int movieId = readInt(scanner, "Введите ID фильма: ");
            Movie movie = system.findMovieById(movieId);
            if (movie != null) {
                movie.printInfo();
                movie.printSeatsMap();
            } else {
                System.out.println("Ошибка: фильм с ID " + movieId + " не найден.");
            }
        } else {
            System.out.println("Некорректный выбор подменю.");
        }
    }

    // Оформление покупки или бронирования билета
    private static void handleTicketOrder(Scanner scanner, BookingSystem system, boolean payNow) {
        if (system.getMovieCount() == 0) {
            System.out.println("Афиша пуста, покупка невозможна.");
            return;
        }

        system.printAllMovies();
        int movieId = readInt(scanner, "Введите ID фильма: ");
        Movie selectedMovie = system.findMovieById(movieId);
        if (selectedMovie == null) {
            System.out.println("Ошибка: фильм с ID " + movieId + " не найден!");
            return;
        }

        if (selectedMovie.getAvailableSeatsCount() == 0) {
            System.out.println("К сожалению, на этот сеанс все места уже заняты!");
            return;
        }

        selectedMovie.printSeatsMap();
        int seatNumber = readInt(scanner, "Выберите номер свободного места (1-" + selectedMovie.getTotalSeats() + "): ");
        if (!selectedMovie.isValidSeatNumber(seatNumber)) {
            System.out.println("Ошибка: некорректный номер места! Доступны места с 1 по " + selectedMovie.getTotalSeats() + ".");
            return;
        }
        if (selectedMovie.isSeatTaken(seatNumber)) {
            System.out.println("Ошибка: место №" + seatNumber + " уже занято! Выберите другое место.");
            return;
        }

        System.out.println("Выберите категорию билета:");
        System.out.println("1. Стандартный билет (базовая цена: " + selectedMovie.getBasePrice() + ")");
        System.out.println("2. VIP-билет (кресло-реклайнер, +50% к базовой цене)");
        int typeChoice = readInt(scanner, "Ваш выбор (1 или 2): ");

        if (typeChoice != 1 && typeChoice != 2) {
            System.out.println("Ошибка: нужно выбрать 1 (Стандарт) или 2 (VIP).");
            return;
        }

        boolean extraOption = false;
        if (typeChoice == 1) {
            int studentAns = readInt(scanner, "Есть ли у вас студенческий билет для скидки 20%? (1 - Да, 0 - Нет): ");
            extraOption = (studentAns == 1);
        } else {
            int popcornAns = readInt(scanner, "Добавить комбо (попкорн + напиток) за +800? (1 - Да, 0 - Нет): ");
            extraOption = (popcornAns == 1);
        }

        system.createTicket(movieId, seatNumber, typeChoice, extraOption, payNow);
    }

    // Подменю просмотра, поиска и фильтрации билетов
    private static void handleTicketsMenu(Scanner scanner, BookingSystem system) {
        System.out.println("\n--- МОИ БИЛЕТЫ ---");
        System.out.println("1. Показать все билеты");
        System.out.println("2. Найти билет по ID");
        System.out.println("3. Фильтр по статусу (только оплаченные — PAID)");
        System.out.println("4. Фильтр по статусу (только забронированные — BOOKED)");
        System.out.println("5. Фильтр билетов по максимальной цене");
        int subChoice = readInt(scanner, "Ваш выбор: ");

        if (subChoice == 1) {
            system.printAllTickets();
        } else if (subChoice == 2) {
            int ticketId = readInt(scanner, "Введите ID билета: ");
            Ticket ticket = system.findTicketById(ticketId);
            if (ticket != null) {
                ticket.printInfo();
            } else {
                System.out.println("Билет с ID " + ticketId + " не найден.");
            }
        } else if (subChoice == 3) {
            system.filterTicketsByStatus("PAID");
        } else if (subChoice == 4) {
            system.filterTicketsByStatus("BOOKED");
        } else if (subChoice == 5) {
            double maxPrice = readDouble(scanner, "Введите максимальную итоговую стоимость билета: ");
            system.filterTicketsByMaxPrice(maxPrice);
        } else {
            System.out.println("Некорректный выбор подменю.");
        }
    }

    // Подменю добавления и удаления фильмов в афише
    private static void handleManageMovies(Scanner scanner, BookingSystem system) {
        System.out.println("\n--- УПРАВЛЕНИЕ АФИШЕЙ ---");
        System.out.println("1. Добавить новый фильм");
        System.out.println("2. Удалить фильм по ID");
        int subChoice = readInt(scanner, "Ваш выбор: ");

        if (subChoice == 1) {
            System.out.print("Название фильма: ");
            String title = scanner.hasNextLine() ? scanner.nextLine() : "";
            System.out.print("Жанр: ");
            String genre = scanner.hasNextLine() ? scanner.nextLine() : "";
            System.out.print("Время сеанса (например, 19:30): ");
            String time = scanner.hasNextLine() ? scanner.nextLine() : "";
            double price = readDouble(scanner, "Базовая цена билета: ");
            int seats = readInt(scanner, "Количество мест в зале (1-100): ");

            if (system.addMovie(title, genre, time, price, seats)) {
                System.out.println("Фильм \"" + title.trim() + "\" успешно добавлен в афишу!");
            }
        } else if (subChoice == 2) {
            system.printAllMovies();
            int deleteId = readInt(scanner, "Введите ID фильма для удаления: ");
            system.removeMovie(deleteId);
        } else {
            System.out.println("Некорректный выбор подменю.");
        }
    }

    // Безопасное чтение целого числа с защитой от некорректного ввода букв
    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return 0;
            }
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка ввода: пожалуйста, введите целое число!");
            }
        }
    }

    // Безопасное чтение дробного числа (для цен и баланса)
    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return 0.0;
            }
            String input = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка ввода: пожалуйста, введите число!");
            }
        }
    }
}
