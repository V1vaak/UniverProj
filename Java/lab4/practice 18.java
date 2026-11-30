//Задача 1
public class Main {
    public static void main(String[] args) {
        Exception1 ex = new Exception1();
        ex.exceptionDemo();
    }
}

class Exception1 {
    public void exceptionDemo() {
        try {
            System.out.println(2 / 0);
        } catch (ArithmeticException e) {
            System.out.println("Attempted division by zero");
        }
    }
}

//Задача 2
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Exception2 ex = new Exception2();
        ex.exceptionDemo();
    }
}

class Exception2 {
    public void exceptionDemo() {
        Scanner myScanner = new Scanner(System.in);
        System.out.print("Enter an integer: ");
        String intString = myScanner.next();
        int i = Integer.parseInt(intString);
        System.out.println(2 / i);
        myScanner.close();
    }
}



//Задача 3,4
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Exception2 ex = new Exception2();
        ex.exceptionDemo();
    }
}

class Exception2 {
    public void exceptionDemo() {
        Scanner myScanner = new Scanner(System.in);
        System.out.print("Enter an integer: ");
        String intString = myScanner.next();
        
        try {
            int i = Integer.parseInt(intString);
            System.out.println(2 / i);
        } catch (ArithmeticException e) {
            System.out.println("ArithmeticException: division by zero");
        } catch (NumberFormatException e) {
            System.out.println("NumberFormatException: invalid input format");
        } catch (Exception e) {
            System.out.println("Generic Exception: " + e.getMessage());
        } finally {
            System.out.println("Finally block executed");
            myScanner.close();
        }
    }
}



//Задача 5
public class Main {
    public static void main(String[] args) {
        ThrowsDemo demo = new ThrowsDemo();
        try {
            demo.getDetails(null);
        } catch (NullPointerException e) {
            System.out.println("Caught: " + e.getMessage());
        }
    }
}

class ThrowsDemo {
    public void getDetails(String key) {
        if (key == null) {
            throw new NullPointerException("null key in getDetails");
        }
        System.out.println("Key is: " + key);
    }
}


//Задача 6
public class Main {
    public static void main(String[] args) {
        ThrowsDemo demo = new ThrowsDemo();
        demo.printMessage("CorrectKey");
        
        try {
            demo.printMessage(null);
        } catch (NullPointerException e) {
            System.out.println("Caught in main: " + e.getMessage());
        }
    }
}

class ThrowsDemo {
    public void printMessage(String key) {
        try {
            String message = getDetails(key);
            System.out.println(message);
        } catch (NullPointerException e) {
            System.out.println("Exception caught in printMessage: " + e.getMessage());
        }
    }

    public String getDetails(String key) {
        if (key == null) {
            throw new NullPointerException("null key in getDetails");
        }
        return "data for " + key;
    }
}



//Задача 7
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ThrowsDemo demo = new ThrowsDemo();
        demo.getKey();
    }
}

class ThrowsDemo {
    public void getKey() {
        Scanner myScanner = new Scanner(System.in);
        System.out.print("Enter key: ");
        String key = myScanner.next();
        printDetails(key);
    }

    public void printDetails(String key) {
        try {
            String message = getDetails(key);
            System.out.println(message);
        } catch (Exception e) {
            throw e;
        }
    }

    private String getDetails(String key) throws Exception {
        if (key.equals("")) {
            throw new Exception("Key set to empty string");
        }
        return "data for " + key;
    }
}



//Задача 8
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ThrowsDemo demo = new ThrowsDemo();
        demo.getKey();
    }
}

class ThrowsDemo {
    public void getKey() {
        Scanner myScanner = new Scanner(System.in);
        boolean success = false;
        
        while (!success) {
            System.out.print("Enter key: ");
            String key = myScanner.next();
            
            try {
                printDetails(key);
                success = true;
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage() + ". Try again.");
            }
        }
        myScanner.close();
    }

    public void printDetails(String key) throws Exception {
        String message = getDetails(key);
        System.out.println(message);
    }

    private String getDetails(String key) throws Exception {
        if (key.equals("")) {
            throw new Exception("Key set to empty string");
        }
        return "data for " + key;
    }
}
