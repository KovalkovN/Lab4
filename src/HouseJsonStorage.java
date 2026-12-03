import com.fasterxml.jackson.core.type.*;
import com.fasterxml.jackson.databind.*;
import java.io.*;
import java.text.*;
import java.util.*;

public class HouseJsonStorage {

    private ObjectMapper createMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setDateFormat(new SimpleDateFormat("dd.MM.yyyy"));
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return mapper;
    }

    public List<House> readFromJson(String filePath) throws Exception {
        File file = new File(filePath);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        ObjectMapper mapper = createMapper();
        return mapper.readValue(file, new TypeReference<List<House>>() {});
    }

    public void writeToJson(String filePath, Collection<House> houses) throws Exception {
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        ObjectMapper mapper = createMapper();
        mapper.writeValue(file, houses);
    }
}
