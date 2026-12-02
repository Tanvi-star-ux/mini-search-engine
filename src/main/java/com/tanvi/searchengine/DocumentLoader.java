package com.tanvi.searchengine;
import com.opencsv.CSVReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
public class DocumentLoader
{
    public static List<Document> load(String filepath) throws Exception {
        List<Document> docs = new ArrayList<>();
        try (CSVReader reader = new CSVReader(
                Files.newBufferedReader(Path.of(filepath), StandardCharsets.UTF_8))) {
            reader.readNext();
            String[] row;
            int id = 0;
            while ((row = reader.readNext()) != null) {
                if (row.length < 3) continue;
                String description = row[1].trim();
                String tag = row[2].trim();
                int split = description.indexOf(" ");
                String title = split > 0 ? description.substring(0, split) : description;
                docs.add(new Document(id++, title, description, tag));


            }
        }
        return docs;
    }
}