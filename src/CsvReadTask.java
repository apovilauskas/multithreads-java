import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CsvReadTask implements Runnable{

    private static final Object PRINT_LOCK = new Object();
    private final File file;
    private final List<Person> personList;
    private final int number;

    public CsvReadTask(int number) {
        personList = new ArrayList<>();
        this.number = number; //which thread 1-3
        this.file = new File("data/MOCK_DATA"+number+".csv");
    }

    @Override
    public void run() {
        try(Scanner scanner = new Scanner(file)){
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }
            int linesRead =0;
            while(scanner.hasNextLine()){
                String row = scanner.nextLine();
                String[] values = row.split(",");
                if (values.length != 8) {
                    System.out.println("Thread " + number + ": skipped invalid row: " + row);
                    continue;
                }
                Person person = new Person(Long.parseLong(values[0]),values[1],values[2],values[3],
                        values[4],values[5],values[6], LocalDate.parse(values[7]));
                personList.add(person);
                linesRead ++;
                if (linesRead % 100 == 0) {
                    synchronized (PRINT_LOCK) {
                        System.out.println("Thread " + number + ": " + linesRead + " lines read");
                    }
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
            System.out.println("Thread "+number +": process finished.");
        } catch (FileNotFoundException e) {
            System.out.println("CSV: file not found " + file + " " + e);
        }
    }

    public List<Person> getPersonList() {
        return new ArrayList<>(personList);
    }

}
