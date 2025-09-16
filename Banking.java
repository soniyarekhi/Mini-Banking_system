import java.io.*;
import java.util.*;
import java.text.SimpleDateFormat;

interface Payment {
  void deposit(double amount);

  void withdraw(double amount);

  void checkBalance();

  void transfer(UserSession toUser, double amount);
}

class BankLedger {
  private static final String BANK_LEDGER_FILE = "Bank_Ledger.txt";

  public static synchronized void log(String entry) {
    try (FileWriter fw = new FileWriter(BANK_LEDGER_FILE, true)) {
      fw.write(entry + "\n");
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}

class User {
  String id;
  String name;
  double balance;
  String ledgerFile;

  public User(String id, String name, double balance) {
    this.id = id;
    this.name = name;
    this.balance = balance;
    this.ledgerFile = "User_" + id + "_ledger.txt";
    initLedger();
  }

  private void initLedger() {
    try (FileWriter fw = new FileWriter(ledgerFile, false)) {
      fw.write("User: " + name + "\n");
      fw.write("UserID: " + id + "\n");
      fw.write("-------------------------\n");
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public synchronized void updateLedger(String entry) {
    try (FileWriter fw = new FileWriter(ledgerFile, true)) {
      fw.write(entry + "\n");
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}

class UserSession extends Thread implements Payment {
  User user;
  Scanner sc;

  public UserSession(User user) {
    this.user = user;
    this.sc = new Scanner(System.in);
  }

  private String timestamp() {
    return "[" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "]";
  }

  public void deposit(double amount) {
    user.balance += amount;
    String entry = timestamp() + " Deposit: " + amount + " | Balance: " + user.balance;
    user.updateLedger(entry);
    BankLedger.log(entry + " | User: " + user.name + " (" + user.id + ")");
    System.out.println("Deposited " + amount + ". Balance: " + user.balance);
  }

  public void withdraw(double amount) {
    if (user.balance >= amount) {
      user.balance -= amount;
      String entry = timestamp() + " Withdraw: " + amount + " | Balance: " + user.balance;
      user.updateLedger(entry);
      BankLedger.log(entry + " | User: " + user.name + " (" + user.id + ")");
      System.out.println("Withdrew " + amount + ". Balance: " + user.balance);
    } else {
      System.out.println("Insufficient balance!");
    }
  }

  public void checkBalance() {
    String entry = timestamp() + " Balance Check | Balance: " + user.balance;
    user.updateLedger(entry);
    BankLedger.log(entry + " | User: " + user.name + " (" + user.id + ")");
    System.out.println("Balance: " + user.balance);
  }

  public void transfer(UserSession toUser, double amount) {
    if (this.user.balance >= amount) {
      this.user.balance -= amount;
      String senderEntry = timestamp() + " Sent: " + amount + " to " + toUser.user.name + " (" + toUser.user.id
          + ") | Balance: " + this.user.balance;
      this.user.updateLedger(senderEntry);
      BankLedger.log(senderEntry + " | User: " + this.user.name + " (" + this.user.id + ")");
      toUser.receive(amount, this.user);
      System.out.println("Transferred " + amount + " to " + toUser.user.name);
    } else {
      System.out.println("Insufficient balance to transfer!");
    }
  }

  public void receive(double amount, User fromUser) {
    this.user.balance += amount;
    String receiverEntry = timestamp() + " Received: " + amount + " from " + fromUser.name + " (" + fromUser.id
        + ") | Balance: " + this.user.balance;
    this.user.updateLedger(receiverEntry);
    BankLedger.log(receiverEntry + " | User: " + this.user.name + " (" + this.user.id + ")");
    System.out.println("[NOTIFICATION for " + this.user.name + "] You received " + amount + " from " + fromUser.name);
  }

  public void run() {
    while (true) {
      System.out.println("\n--- Menu for " + user.name + " ---");
      System.out.println("1. Deposit\n2. Withdraw\n3. Check Balance\n4. Transfer\n5. Exit");
      System.out.print("Choice: ");
      int choice = sc.nextInt();

      switch (choice) {
        case 1:
          System.out.print("Amount: ");
          deposit(sc.nextDouble());
          break;
        case 2:
          System.out.print("Amount: ");
          withdraw(sc.nextDouble());
          break;
        case 3:
          checkBalance();
          break;
        case 4:
          System.out.print("Enter recipient user ID: ");
          String uid = sc.next();
          UserSession toUser = BankSystem.getUserSession(uid);
          if (toUser != null) {
            System.out.print("Amount: ");
            double amt = sc.nextDouble();
            transfer(toUser, amt);
          } else {
            System.out.println("User not found!");
          }
          break;
        case 5:
          System.out.println("Exiting session for " + user.name);
          return;
        default:
          System.out.println("Invalid choice!");
      }
    }
  }
}

class BankSystem {
  private static Map<String, UserSession> sessions = new HashMap<>();
  private static Scanner sc = new Scanner(System.in);
  private static int userCount = 1;

  public static UserSession getUserSession(String id) {
    return sessions.get(id);
  }

  public static void main(String[] args) {
    while (true) {
      System.out.println("\n=== Bank System ===");
      System.out.println("1. Create New User");
      System.out.println("2. Start Session");
      System.out.println("3. Exit");
      System.out.print("Choice: ");
      int choice = sc.nextInt();

      switch (choice) {
        case 1:
          System.out.print("Enter name: ");
          String name = sc.next();
          System.out.print("Enter initial balance: ");
          double bal = sc.nextDouble();
          String id = "U" + (1000 + userCount++);
          User newUser = new User(id, name, bal);
          UserSession session = new UserSession(newUser);
          sessions.put(id, session);
          System.out.println("User created with ID: " + id);
          break;
        case 2:
          System.out.print("Enter User ID: ");
          String uid = sc.next();
          UserSession us = sessions.get(uid);
          if (us != null) {
            us.start();
          } else {
            System.out.println("User not found!");
          }
          break;
        case 3:
          System.out.println("Exiting Bank System...");
          return;
        default:
          System.out.println("Invalid choice!");
      }
    }
  }
}
