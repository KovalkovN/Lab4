import java.io.*;
import java.text.*;
import java.util.*;

public class MenuController {

    private DatabaseManager db = DatabaseManager.getInstance();
    private SecurityAndZipHelper securityHelper = new SecurityAndZipHelper();
    private HouseDirector director = new HouseDirector();

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");
    private BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

    public void run() {
        dateFormat.setLenient(false);
        loadInitialData();

        boolean running = true;
        while (running) {
            printMenu();
            try {
                String choiceStr = reader.readLine();
                if (choiceStr == null) {
                    break;
                }
                int choice = Integer.parseInt(choiceStr.trim());

                switch (choice) {
                    case 1:
                        showAllHousesIterator();
                        break;
                    case 2:
                        showMapHouses();
                        break;
                    case 3:
                        addNewHouse();
                        break;
                    case 4:
                        buildPresetCottage();
                        break;
                    case 5:
                        updateHouse();
                        break;
                    case 6:
                        removeHouse();
                        break;
                    case 7:
                        sortMenu();
                        break;
                    case 8:
                        saveAll();
                        break;
                    case 9:
                        loadAll();
                        break;
                    case 10:
                        securityAndZipDemo();
                        break;
                    case 0:
                        running = false;
                        System.out.println("Выход из программы.");
                        break;
                    default:
                        System.out.println("Неверный пункт меню.");
                }
            } catch (Exception e) {
                System.out.println("Ошибка ввода: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\nМеню:");
        System.out.println("1. Показать список домов");
        System.out.println("2. Показать дома из карты");
        System.out.println("3. Собрать и добавить дом");
        System.out.println("4. Собрать типовой коттедж");
        System.out.println("5. Редактировать дом");
        System.out.println("6. Удалить дом");
        System.out.println("7. Сортировать дома");
        System.out.println("8. Сохранить в файлы");
        System.out.println("9. Загрузить из файла");
        System.out.println("10. Проверить шифрование и архивацию");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    private void loadInitialData() {
        try {
            db.loadFromTxt();
            System.out.println("Загружено домов из файла: " + db.getListStorage().size());
            System.out.println("Ошибки записаны в " + db.getLogPath());
        } catch (Exception e) {
            System.out.println("Не удалось загрузить данные: " + e.getMessage());
        }
    }

    private void showAllHousesIterator() {
        System.out.println("\nСписок домов:");
        if (db.getListStorage().size() == 0) {
            System.out.println("Список пуст.");
            return;
        }
        Iterator<House> iterator = db.getListStorage().iterator();
        while (iterator.hasNext()) {
            House h = iterator.next();
            System.out.println(h);
        }
    }

    private void showMapHouses() {
        System.out.println("\nДома из карты:");
        if (db.getMapStorage().size() == 0) {
            System.out.println("Карта пуста.");
            return;
        }
        for (House h : db.getMapStorage().getAll()) {
            System.out.println(h);
        }
    }

    private void addNewHouse() throws Exception {
        System.out.println("\nСборка и добавление дома:");
        System.out.print("Введите id: ");
        int id = Integer.parseInt(reader.readLine().trim());

        if (db.getMapStorage().getById(id) != null) {
            System.out.println("Дом с таким id уже существует.");
            return;
        }

        System.out.print("Модель: ");
        String model = reader.readLine().trim();

        System.out.print("Тип: ");
        String type = reader.readLine().trim();

        System.out.print("Количество этажей: ");
        int floors = Integer.parseInt(reader.readLine().trim());

        System.out.print("Площадь: ");
        double area = Double.parseDouble(reader.readLine().trim().replace(',', '.'));

        System.out.print("Дата сборки: ");
        Date date = dateFormat.parse(reader.readLine().trim());

        System.out.print("Цена: ");
        double price = Double.parseDouble(reader.readLine().trim().replace(',', '.'));

        HouseBuilder builder = new StandardHouseBuilder();
        House house = director.buildCustomHouse(builder, id, model, type, floors, area, date, price);

        db.getListStorage().add(house);
        db.getMapStorage().add(house);
        db.saveToTxt();

        System.out.println("Дом успешно собран и добавлен.");
    }

    private void buildPresetCottage() throws Exception {
        System.out.println("\nСборка типового коттеджа:");
        System.out.print("Введите id: ");
        int id = Integer.parseInt(reader.readLine().trim());

        if (db.getMapStorage().getById(id) != null) {
            System.out.println("Дом с таким id уже существует.");
            return;
        }

        HouseBuilder builder = new CottageHouseBuilder();
        House house = director.buildPresetHouse(builder, id, new Date());

        db.getListStorage().add(house);
        db.getMapStorage().add(house);
        db.saveToTxt();

        System.out.println("Собран типовой коттедж: " + house);
    }

    private void updateHouse() throws Exception {
        System.out.println("\nРедактирование дома:");
        System.out.print("Введите id дома: ");
        int id = Integer.parseInt(reader.readLine().trim());

        House existing = db.getMapStorage().getById(id);
        if (existing == null) {
            System.out.println("Дом с id " + id + " не найден.");
            return;
        }

        System.out.print("Модель [" + existing.getModel() + "]: ");
        String model = reader.readLine().trim();
        if (model.isEmpty()) model = existing.getModel();

        System.out.print("Тип [" + existing.getType() + "]: ");
        String type = reader.readLine().trim();
        if (type.isEmpty()) type = existing.getType();

        System.out.print("Количество этажей [" + existing.getFloors() + "]: ");
        String floorsStr = reader.readLine().trim();
        int floors = floorsStr.isEmpty() ? existing.getFloors() : Integer.parseInt(floorsStr);

        System.out.print("Площадь [" + existing.getArea() + "]: ");
        String areaStr = reader.readLine().trim().replace(',', '.');
        double area = areaStr.isEmpty() ? existing.getArea() : Double.parseDouble(areaStr);

        System.out.print("Дата сборки [" + dateFormat.format(existing.getBuildDate()) + "]: ");
        String dateStr = reader.readLine().trim();
        Date date = dateStr.isEmpty() ? existing.getBuildDate() : dateFormat.parse(dateStr);

        System.out.print("Цена [" + existing.getPrice() + "]: ");
        String priceStr = reader.readLine().trim().replace(',', '.');
        double price = priceStr.isEmpty() ? existing.getPrice() : Double.parseDouble(priceStr);

        HouseBuilder builder = new StandardHouseBuilder();
        House updated = director.buildCustomHouse(builder, id, model, type, floors, area, date, price);

        db.getListStorage().update(id, updated);
        db.getMapStorage().update(id, updated);
        db.saveToTxt();

        System.out.println("Дом с id " + id + " успешно обновлен.");
    }

    private void removeHouse() throws Exception {
        System.out.println("\nУдаление дома:");
        System.out.print("Введите id дома для удаления: ");
        int id = Integer.parseInt(reader.readLine().trim());

        boolean removedFromList = db.getListStorage().remove(id);
        boolean removedFromMap = db.getMapStorage().remove(id);

        if (removedFromList || removedFromMap) {
            db.saveToTxt();
            System.out.println("Дом с id " + id + " успешно удален.");
        } else {
            System.out.println("Дом с id " + id + " не найден.");
        }
    }

    private void sortMenu() throws Exception {
        System.out.println("\nСортировка домов:");
        System.out.println("1. По цене (по возрастанию)");
        System.out.println("2. По цене (по убыванию)");
        System.out.println("3. По площади");
        System.out.println("4. По дате сборки");
        System.out.println("5. По названию модели");
        System.out.print("Выберите вариант: ");

        int sortChoice = Integer.parseInt(reader.readLine().trim());
        switch (sortChoice) {
            case 1:
                db.getListStorage().sort((h1, h2) -> Double.compare(h1.getPrice(), h2.getPrice()));
                break;
            case 2:
                db.getListStorage().sort((h1, h2) -> Double.compare(h2.getPrice(), h1.getPrice()));
                break;
            case 3:
                db.getListStorage().sort((h1, h2) -> Double.compare(h1.getArea(), h2.getArea()));
                break;
            case 4:
                db.getListStorage().sort((h1, h2) -> h1.getBuildDate().compareTo(h2.getBuildDate()));
                break;
            case 5:
                db.getListStorage().sort((h1, h2) -> h1.getModel().compareToIgnoreCase(h2.getModel()));
                break;
            default:
                System.out.println("Неверный выбор.");
                return;
        }

        System.out.println("Сортировка выполнена.");
        showAllHousesIterator();
    }

    private void saveAll() {
        try {
            db.saveAllFormats();
            System.out.println("Данные сохранены в файлы.");
        } catch (Exception e) {
            System.out.println("Ошибка при сохранении: " + e.getMessage());
        }
    }

    private void loadAll() throws Exception {
        System.out.println("\nОткуда загрузить данные:");
        System.out.println("1. Из текстового файла");
        System.out.println("2. Из XML файла");
        System.out.println("3. Из JSON файла");
        System.out.print("Выберите вариант: ");

        int choice = Integer.parseInt(reader.readLine().trim());
        if (choice == 1) {
            db.loadFromTxt();
            System.out.println("Загружено домов: " + db.getListStorage().size());
            showAllHousesIterator();
        } else if (choice == 2) {
            int count = db.loadFromXml();
            System.out.println("Загружено домов: " + count);
            showAllHousesIterator();
        } else if (choice == 3) {
            int count = db.loadFromJson();
            System.out.println("Загружено домов: " + count);
            showAllHousesIterator();
        }
    }

    private void securityAndZipDemo() throws Exception {
        System.out.println("\nШифрование и архивация:");

        System.out.print("Введите пароль для хеширования: ");
        String pass = reader.readLine();
        String md5 = securityHelper.hashPasswordMd5(pass);
        System.out.println("Хеш MD5: " + md5);

        System.out.print("Введите ключ для шифрования: ");
        String key = reader.readLine();
        if (key == null || key.isEmpty()) {
            System.out.println("Ключ не может быть пустым.");
            return;
        }
        String sampleText = "Конфиденциальные данные фабрики домов";
        String encrypted = securityHelper.encrypt(sampleText, key);
        String decrypted = securityHelper.decrypt(encrypted, key);
        System.out.println("Оригинал: " + sampleText);
        System.out.println("Зашифровано (AES): " + encrypted);
        System.out.println("Расшифровано (AES): " + decrypted);

        securityHelper.zipFile(db.getTxtPath(), db.getZipPath());
        System.out.println("Файл " + db.getTxtPath() + " упакован в архив " + db.getZipPath());
    }
}
