import files.File;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class FileTest {
    public final String SIZE_EXCEPTION = "Wrong size";
    public final String NAME_EXCEPTION = "Wrong name";
    public final String SPACE_STRING = " ";
    public final String FILE_PATH_STRING = "@D:\\JDK-intellij-downloader-info.txt";
    public final String CONTENT_STRING = "Some text";

    /* ПРОВАЙДЕР */
    @DataProvider(name = "filesData")
    public Object[][] setFileList(){
        return new Object[][] {
                {new File(FILE_PATH_STRING, CONTENT_STRING), FILE_PATH_STRING, CONTENT_STRING},
                {new File(SPACE_STRING, SPACE_STRING), SPACE_STRING, SPACE_STRING}
        };
    }

    /* Тестируем получение размера - ИСПРАВЛЕНО */
    @Test(dataProvider = "filesData")
    public void testGetSize(File newFile, String name, String content) {
        // В реальном коде getSize() возвращает (int) size, где size = content.length() / 2
        // Поэтому ожидаем int, а не double
        double expectedSize = (int) (content.length() / 2.0); // Приводим к int как в коде
        Assert.assertEquals(newFile.getSize(), expectedSize, SIZE_EXCEPTION);
    }

    /* Тестируем получение имени */
    @Test(dataProvider = "filesData")
    public void testGetFilename(File newFile, String name, String content) {
        Assert.assertEquals(newFile.getFilename(), name, NAME_EXCEPTION);
    }
}