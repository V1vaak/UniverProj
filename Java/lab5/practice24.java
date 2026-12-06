import java.awt.BorderLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.*;

// Практическая работа 24. Абстрактная фабрика
public class Practice24 {
    public static void main(String[] args) {
        ComplexAbstractFactory numbers = new ConcreteFactory();
        System.out.println(numbers.createComplex());
        System.out.println(numbers.createComplex(3, -2));

        AbstractChairFactory chairs = new ChairFactory();
        Client client = new Client();
        VictorianChair victorian = chairs.createVictorianChair();
        FunctionalChair functional = chairs.createFunctionalChair();
        MagicChair magic = chairs.createMagicChair();

        client.sit(victorian);
        System.out.println("Возраст стула: " + victorian.getAge());
        client.sit(functional);
        System.out.println("2 + 3 = " + functional.sum(2, 3));
        client.sit(magic);
        magic.doMagic();

        if (args.length == 0) {
            SwingUtilities.invokeLater(() ->
                    new Editor(new CreateTextDocument()).setVisible(true));
        }
    }

    // Задача 1. Фабрика комплексных чисел
    interface ComplexAbstractFactory {
        Complex createComplex();
        Complex createComplex(int real, int imaginary);
    }

    static class ConcreteFactory implements ComplexAbstractFactory {
        public Complex createComplex() {
            return createComplex(0, 0);
        }

        public Complex createComplex(int real, int imaginary) {
            return new Complex(real, imaginary);
        }
    }

    static class Complex {
        private final int real;
        private final int imaginary;

        Complex(int real, int imaginary) {
            this.real = real;
            this.imaginary = imaginary;
        }

        @Override
        public String toString() {
            String sign = imaginary < 0 ? " - " : " + ";
            return real + sign + Math.abs((long) imaginary) + "i";
        }
    }

    // Задача 2. Фабрика стульев
    interface Chair {
        String getName();
    }

    static class VictorianChair implements Chair {
        private final int age;

        VictorianChair(int age) {
            this.age = age;
        }

        int getAge() {
            return age;
        }

        public String getName() {
            return "Викторианский стул";
        }
    }

    static class FunctionalChair implements Chair {
        int sum(int a, int b) {
            return a + b;
        }

        public String getName() {
            return "Многофункциональный стул";
        }
    }

    static class MagicChair implements Chair {
        void doMagic() {
            System.out.println("Стул стал невидимым!");
        }

        public String getName() {
            return "Магический стул";
        }
    }

    interface AbstractChairFactory {
        VictorianChair createVictorianChair();
        FunctionalChair createFunctionalChair();
        MagicChair createMagicChair();
    }

    static class ChairFactory implements AbstractChairFactory {
        public VictorianChair createVictorianChair() {
            return new VictorianChair(100);
        }

        public FunctionalChair createFunctionalChair() {
            return new FunctionalChair();
        }

        public MagicChair createMagicChair() {
            return new MagicChair();
        }
    }

    static class Client {
        void sit(Chair chair) {
            System.out.println("Сажусь. " + chair.getName());
        }
    }

    // Задача 3. Каркас редактора и фабрика текстовых документов
    interface IDocument {
        JComponent getView();
        void save(Path path) throws IOException;
    }

    interface ICreateDocument {
        IDocument createNew();
        IDocument createOpen(Path path) throws IOException;
    }

    static class TextDocument implements IDocument {
        private final JTextArea textArea = new JTextArea();

        TextDocument(String text) {
            textArea.setText(text);
        }

        public JComponent getView() {
            return new JScrollPane(textArea);
        }

        public void save(Path path) throws IOException {
            Files.writeString(path, textArea.getText());
        }
    }

    static class CreateTextDocument implements ICreateDocument {
        public IDocument createNew() {
            return new TextDocument("");
        }

        public IDocument createOpen(Path path) throws IOException {
            return new TextDocument(Files.readString(path));
        }
    }

    static class Editor extends JFrame {
        private final ICreateDocument factory;
        private final JPanel content = new JPanel(new BorderLayout());
        private final JFileChooser chooser = new JFileChooser();
        private IDocument document;
        private Path currentPath;

        Editor(ICreateDocument factory) {
            super("Редактор");
            this.factory = factory;
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setSize(500, 350);
            setLocationRelativeTo(null);
            setContentPane(content);

            JMenu fileMenu = new JMenu("File");
            addItem(fileMenu, "New", () -> showDocument(factory.createNew(), null));
            addItem(fileMenu, "Open", this::open);
            addItem(fileMenu, "Save", this::save);
            addItem(fileMenu, "Exit", this::dispose);

            JMenuBar menuBar = new JMenuBar();
            menuBar.add(fileMenu);
            setJMenuBar(menuBar);
            showDocument(factory.createNew(), null);
        }

        private void addItem(JMenu menu, String name, Runnable action) {
            JMenuItem item = new JMenuItem(name);
            item.addActionListener(event -> action.run());
            menu.add(item);
        }

        private void showDocument(IDocument newDocument, Path path) {
            document = newDocument;
            currentPath = path;
            setTitle(path == null ? "Редактор" : "Редактор — " + path.getFileName());
            content.removeAll();
            content.add(document.getView(), BorderLayout.CENTER);
            content.revalidate();
            content.repaint();
        }

        private void open() {
            if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }

            Path path = chooser.getSelectedFile().toPath();
            try {
                showDocument(factory.createOpen(path), path);
            } catch (IOException e) {
                showError(e);
            }
        }

        private void save() {
            Path path = currentPath;
            if (path == null) {
                if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                    return;
                }
                path = chooser.getSelectedFile().toPath();
                if (Files.exists(path) && JOptionPane.showConfirmDialog(this,
                        "Заменить существующий файл?", "Сохранение",
                        JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            try {
                document.save(path);
                currentPath = path;
                setTitle("Редактор — " + path.getFileName());
            } catch (IOException e) {
                showError(e);
            }
        }

        private void showError(IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Ошибка работы с файлом", JOptionPane.ERROR_MESSAGE);
        }
    }
}
