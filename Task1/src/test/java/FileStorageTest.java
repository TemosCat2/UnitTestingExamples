import exception.FileNameAlreadyExistsException;
import files.File;
import files.FileStorage;
import org.testng.Assert;
import org.testng.annotations.*;

import java.lang.reflect.Field;
import java.util.List;

public class FileStorageTest {

    public final String MAX_SIZE_EXCEPTION = "DIFFERENT MAX SIZE";
    public final String SPACE_STRING = " ";
    public final String FILE_PATH_STRING = "@D:\\JDK-intellij-downloader-info.txt";
    public final String CONTENT_STRING = "Some text";
    public final String REPEATED_STRING = "AA";
    public final String WRONG_SIZE_CONTENT_STRING = "TEXTtextTEXTtextTEXTtextTEXTtextTEXTtextTEXTtext" +
            "TEXTtextTEXTtextTEXTtextTEXTtextTEXTtext" +
            "TEXTtextTEXTtextTEXTtextTEXTtextTEXTtext" +
            "TEXTtextTEXTtextTEXTtextTEXTtextTEXTtext" +
            "TEXTtextTEXTtextTEXTtextTEXTtextTEXTtext";
    public final String TIC_TOC_TOE_STRING = "tictoctoe.game";

    public final int NEW_SIZE = 100; // УВЕЛИЧИЛ РАЗМЕР, ЧТОБЫ ВСЕ ФАЙЛЫ ПОМЕЩАЛИСЬ
    public final int TWENTY_ONE = 21;
    public final int FIFTY = -50;
    public final int ZERO = 0;

    public FileStorage storage;

    // ИСПРАВЛЕНО: используем @BeforeMethod вместо @BeforeTest
    // Теперь перед КАЖДЫМ тестом создается НОВОЕ хранилище
    @BeforeMethod
    public void setUp() {
        storage = new FileStorage(NEW_SIZE);
    }

    /* ПРОВАЙДЕРЫ */
    @DataProvider(name = "testSizeData")
    public Object[][] newData() {
        return new Object[][]{{TWENTY_ONE}, {FIFTY}, {ZERO}};
    }

    @DataProvider(name = "testFilesForStorage")
    public Object[][] newFiles() {
        return new Object[][] {
                {new File(REPEATED_STRING, CONTENT_STRING)},
                {new File(SPACE_STRING, WRONG_SIZE_CONTENT_STRING)},
                {new File(FILE_PATH_STRING, CONTENT_STRING)}
        };
    }

    @DataProvider(name = "testFilesForDelete")
    public Object[][] filesForDelete() {
        return new Object[][] { {REPEATED_STRING}, {TIC_TOC_TOE_STRING}};
    }

    @DataProvider(name = "testFileForException")
    public Object[][] newExceptionFile() {
        return new Object[][] { {new File(REPEATED_STRING, CONTENT_STRING)} };
    }

    /* Тестирование конструктора */
    @Test(dataProvider = "testSizeData")
    public void testFileStorage(int size) {
        try {
            storage = new FileStorage(size);
            Field field = FileStorage.class.getDeclaredField("maxSize");
            field.setAccessible(true);
            Assert.assertEquals(field.getDouble(storage), (double) size, MAX_SIZE_EXCEPTION);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    /* Тестирование записи файла - ИСПРАВЛЕНО */
    @Test(dataProvider = "testFilesForStorage")
    public void testWrite(File file) throws FileNameAlreadyExistsException {
        // Проверяем, что файла нет в новом хранилище
        Assert.assertFalse(storage.isExists(file.getFilename()));

        // Записываем файл
        boolean result = storage.write(file);

        // Проверяем, что запись успешна (размер хранилища большой - 100)
        Assert.assertTrue(result);

        // Проверяем, что файл теперь существует
        Assert.assertTrue(storage.isExists(file.getFilename()));
    }

    /* Тестирование записи дублирующегося файла */
    @Test(dataProvider = "testFileForException", expectedExceptions = FileNameAlreadyExistsException.class)
    public void testWriteException(File file) throws FileNameAlreadyExistsException {
        // Сначала записываем файл
        storage.write(file);
        // Пытаемся записать тот же файл - должно выбросить исключение
        storage.write(file);
    }

    /* Тестирование проверки существования файла - ИСПРАВЛЕНО */
    @Test(dataProvider = "testFilesForStorage")
    public void testIsExists(File file) throws FileNameAlreadyExistsException {
        // Проверяем, что файла нет
        Assert.assertFalse(storage.isExists(file.getFilename()));

        // Записываем файл
        storage.write(file);

        // Проверяем, что файл теперь существует
        Assert.assertTrue(storage.isExists(file.getFilename()));
    }

    /* Тестирование удаления файла - ИСПРАВЛЕНО */
    @Test(dataProvider = "testFilesForDelete")
    public void testDelete(String fileName) throws FileNameAlreadyExistsException {
        // Создаем файл
        File file = new File(fileName, "content");

        // Записываем его
        storage.write(file);

        // Проверяем, что файл существует
        Assert.assertTrue(storage.isExists(fileName));

        // Удаляем
        boolean deleted = storage.delete(fileName);
        Assert.assertTrue(deleted);

        // Проверяем, что файла больше нет
        Assert.assertFalse(storage.isExists(fileName));
    }

    /* Тестирование получения списка файлов */
    @Test
    public void testGetFiles() throws FileNameAlreadyExistsException {
        // Создаем файлы
        File file1 = new File("test1.txt", "content1");
        File file2 = new File("test2.txt", "content2");

        storage.write(file1);
        storage.write(file2);

        // Проверяем, что список не пустой
        Assert.assertFalse(storage.getFiles().isEmpty());
        Assert.assertEquals(storage.getFiles().size(), 2);
    }

    /* Тестирование получения файла по имени */
    @Test
    public void testGetFile() throws FileNameAlreadyExistsException {
        // Создаем файл
        File file = new File("test.txt", "content");

        // Записываем
        storage.write(file);

        // Получаем файл
        File foundFile = storage.getFile("test.txt");
        Assert.assertNotNull(foundFile);
        Assert.assertEquals(foundFile.getFilename(), "test.txt");
    }

    // ========== МОИ НОВЫЕ ТЕСТЫ ==========

    /* ТЕСТ №1: Проверка, что файл с пустым содержимым создается */
    @Test
    public void testFileWithEmptyContent() throws FileNameAlreadyExistsException {
        File emptyFile = new File("empty.txt", "");
        storage.write(emptyFile);
        Assert.assertTrue(storage.isExists("empty.txt"));
    }

    /* ТЕСТ №2: Проверка удаления несуществующего файла */
    @Test
    public void testDeleteNonExistentFile() {
        boolean deleted = storage.delete("nonexistent.txt");
        Assert.assertFalse(deleted);
    }

    /* ТЕСТ №3: Проверка, что файл с пробелами в имени создается */
    @Test
    public void testFileWithSpacesInName() throws FileNameAlreadyExistsException {
        File fileWithSpaces = new File("my file with spaces.txt", "content");
        storage.write(fileWithSpaces);
        Assert.assertTrue(storage.isExists("my file with spaces.txt"));
    }
}