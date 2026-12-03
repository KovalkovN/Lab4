import java.io.*;
import java.text.*;
import java.util.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class Lab4Test {

    private SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");

    @Test
    void testSingletonInstance() {
        DatabaseManager first = DatabaseManager.getInstance();
        DatabaseManager second = DatabaseManager.getInstance();
        assertSame(first, second);
    }

    @Test
    void testStandardHouseBuilder() throws Exception {
        HouseDirector director = new HouseDirector();
        HouseBuilder builder = new StandardHouseBuilder();
        Date d = sdf.parse("01.05.2024");

        House h = director.buildCustomHouse(builder, 15, "Сканди", "Коттедж", 2, 130.0, d, 110000.0);

        assertEquals(15, h.getId());
        assertEquals("Сканди", h.getModel());
        assertEquals("Коттедж", h.getType());
        assertEquals(2, h.getFloors());
        assertEquals(130.0, h.getArea());
        assertEquals(d, h.getBuildDate());
        assertEquals(110000.0, h.getPrice());
    }

    @Test
    void testCottageHouseBuilder() throws Exception {
        HouseDirector director = new HouseDirector();
        HouseBuilder builder = new CottageHouseBuilder();
        Date d = sdf.parse("10.06.2024");

        House h = director.buildPresetHouse(builder, 25, d);

        assertEquals(25, h.getId());
        assertEquals("Типовой коттедж", h.getModel());
        assertEquals("Коттедж", h.getType());
        assertEquals(2, h.getFloors());
        assertEquals(140.0, h.getArea());
        assertEquals(115000.0, h.getPrice());
    }

    @Test
    void testListAndMapStorageCrud() throws Exception {
        HouseListStorage listStorage = new HouseListStorage();
        HouseMapStorage mapStorage = new HouseMapStorage();
        Date d = sdf.parse("10.05.2022");

        House h1 = new House(10, "Альпы", "Шале", 1, 80.0, d, 60000.0);
        listStorage.add(h1);
        mapStorage.add(h1);

        assertEquals(1, listStorage.size());
        assertEquals(1, mapStorage.size());
        assertNotNull(listStorage.getById(10));
        assertNotNull(mapStorage.getById(10));

        assertTrue(listStorage.remove(10));
        assertTrue(mapStorage.remove(10));
        assertEquals(0, listStorage.size());
        assertEquals(0, mapStorage.size());
    }

    @Test
    void testXmlAndJsonReadWrite() throws Exception {
        HouseXmlStorage xmlStorage = new HouseXmlStorage();
        HouseJsonStorage jsonStorage = new HouseJsonStorage();
        String testXml = "data/test_lab4.xml";
        String testJson = "data/test_lab4.json";

        Date d = sdf.parse("20.02.2024");
        House h = new House(100, "Модель-X", "Вилла", 2, 180.0, d, 175000.0);

        xmlStorage.writeToXml(testXml, List.of(h));
        jsonStorage.writeToJson(testJson, List.of(h));

        List<House> fromXml = xmlStorage.readFromXml(testXml);
        List<House> fromJson = jsonStorage.readFromJson(testJson);

        assertEquals(1, fromXml.size());
        assertEquals(1, fromJson.size());
        assertEquals("Модель-X", fromXml.get(0).getModel());
        assertEquals("Модель-X", fromJson.get(0).getModel());
    }

    @Test
    void testSecurityAndZip() throws Exception {
        SecurityAndZipHelper helper = new SecurityAndZipHelper();

        String md5 = helper.hashPasswordMd5("pass123");
        assertEquals(32, md5.length());

        String encrypted = helper.xorEncryptDecrypt("Дом", "key");
        assertEquals("Дом", helper.xorEncryptDecrypt(encrypted, "key"));

        String sample = "data/test_lab4.txt";
        String zip = "data/test_lab4.zip";
        new File("data").mkdirs();
        java.nio.file.Files.writeString(new File(sample).toPath(), "Тест");

        helper.zipFile(sample, zip);
        assertTrue(new File(zip).exists());
    }
}
