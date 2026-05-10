package etl.extract;

import com.opencsv.CSVReader;
import java.io.FileReader;
import java.util.*;

public class CsvExtractor {
    public List<String[]> extract(String filePath) throws Exception {
        List<String[]> records = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] line;
            reader.readNext(); // skip header
            while ((line = reader.readNext()) != null) {
                records.add(line);
            }
        }
        return records;
    }
}
