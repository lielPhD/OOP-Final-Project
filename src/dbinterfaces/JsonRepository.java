package dbinterfaces;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

abstract class JsonRepository {
    protected static final String DB_DIR = "src/databases/";

    protected final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)  // "2026-12-07" instead of [2026,12,7]
            .enable(SerializationFeature.INDENT_OUTPUT);

    protected <T> List<T> load(String fileName, Class<T> type) throws IOException {
        File file = new File(DB_DIR + fileName);
        if (!file.exists() || file.length() == 0) return new ArrayList<>();

        JavaType listType = mapper.getTypeFactory()
                .constructCollectionType(List.class, type);
        return mapper.readValue(file, listType);
    }

    protected <T> void save(String fileName, List<T> items) throws IOException {
        File file = new File(DB_DIR + fileName);
        file.getParentFile().mkdirs();

        // write to a temp file first, then swap it in, so a crash can't corrupt the real file
        File temp = new File(DB_DIR + fileName + ".tmp");
        mapper.writeValue(temp, items);
        Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }
}
