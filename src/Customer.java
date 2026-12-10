// Класс Клиент (покупатель) — демонстрирует инкапсуляцию, работу с балансом и проверки граничных условий
public class Customer implements Printable {
    private String name;
    private double balance;

    // Основной конструктор
    public Customer(String name, double balance) {
        setName(name);
        setBalance(balance);
    }

    // Перегруженный конструктор (Полиморфизм) — клиент с нулевым начальным балансом
    public Customer(String name) {
        this(name, 0.0);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name.trim();
        } else {
            System.out.println("Предупреждение: имя не может быть пустым. Установлено имя 'Гость'.");
            if (this.name == null) {
                this.name = "Гость";
            }
        }
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        if (balance >= 0) {
            this.balance = balance;
        } else {
            System.out.println("Ошибка: баланс не может быть отрицательным. Установлен 0.");
            this.balance = 0;
        }
    }

    // Пополнение баланса с проверкой на положительное число
    public boolean deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Ошибка: сумма пополнения должна быть больше 0!");
            return false;
        }
        this.balance += amount;
        System.out.println("Баланс успешно пополнен на " + amount + ". Текущий баланс: " + this.balance);
        return true;
    }

    // Списание средств при покупке билета
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Ошибка: сумма списания должна быть положительной!");
            return false;
        }
        if (this.balance < amount) {
            System.out.println("Ошибка: недостаточно средств! Нужно: " + amount + ", на балансе: " + this.balance);
            return false;
        }
        this.balance -= amount;
        return true;
    }

    @Override
    public void printInfo() {
        System.out.println("Клиент: " + name + " | Текущий баланс: " + balance);
    }
}
