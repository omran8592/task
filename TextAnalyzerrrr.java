

package TextAnalyzer;

public class TextAnalyzerrrr {
    public static void main(String[] args) throws InterruptedException {
        String inputText = """
                Hi, I’m A.

                Contact me at a@short.com or support@example.org.

                You can also reach us via our assistant: info@company.net.

                Call us at 01012121212 or 01156789012 or 01234567890 or 01512345678.

                My friends: Al, Bo, Ann, Joe, Z, K, Moe.

                Random words: supercalifragilisticexpialidocious, ok, i, no.

                End of file. Good luck!
                """;

        SharedData data = new SharedData(inputText);

        Thread nameThread = new Thread(new NameFinder(data));
        Thread emailThread = new Thread(new EmailHider(data));
        Thread phoneThread = new Thread(new PhoneExtractor(data));

        nameThread.start();
        emailThread.start();
        phoneThread.start();

        nameThread.join();
        emailThread.join();
        phoneThread.join();

        System.out.println("=== Final Text ===");
        System.out.println(data.getText());

        System.out.println("\n=== Names (Capitalized < 3 letters) ===");
        data.getNames().forEach(System.out::println);

        System.out.println("\n=== Phone Numbers ===");
        data.getPhones().forEach(System.out::println);
    }
}

class SharedData {
    private String text;
    private final java.util.List<String> names = new java.util.ArrayList<>();
    private final java.util.List<String> phones = new java.util.ArrayList<>();

    public SharedData(String text) {
        this.text = text;
    }

    public synchronized String getText() {
        return text;
    }

    public synchronized void setText(String newText) {
        this.text = newText;
    }

    public synchronized void addName(String name) {
        names.add(name);
    }

    public synchronized void addPhone(String phone) {
        phones.add(phone);
    }

    public synchronized java.util.List<String> getNames() {
        return names;
    }

    public synchronized java.util.List<String> getPhones() {
        return phones;
    }
}

class NameFinder implements Runnable {
    private final SharedData data;

    public NameFinder(SharedData data) {
        this.data = data;
    }

    @Override
    public void run() {
        String[] words = data.getText().split("\\s+");
        for (String word : words) {
            word = word.replaceAll("[^A-Za-z]", "");
            if (word.length() > 0 && word.length() < 3 && Character.isUpperCase(word.charAt(0))) {
                data.addName(word);
            }
        }
    }
}

class EmailHider implements Runnable {
    private final SharedData data;

    public EmailHider(SharedData data) {
        this.data = data;
    }

    @Override
    public void run() {
        String result = data.getText().replaceAll("[\\w.%-]+@[\\w.-]+\\.[A-Za-z]{2,6}", "[EMAIL_HIDDEN]");
        data.setText(result);
    }
}

class PhoneExtractor implements Runnable {
    private final SharedData data;

    public PhoneExtractor(SharedData data) {
        this.data = data;
    }

    @Override
    public void run() {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\\b01[0-2,5]\\d{8}\\b");
        java.util.regex.Matcher matcher = pattern.matcher(data.getText());
        while (matcher.find()) {
            data.addPhone(matcher.group());
        }
    }
}
