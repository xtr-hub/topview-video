import com.topview.util.FileUtil;

import java.util.List;

import static com.topview.util.FileUtil.getAllClass;

public class FileUtilTest {
    public static void main(String[] args) {
        List<Class<?>> classes = getAllClass(FileUtilTest.class);
        System.out.println("扫描到的类数量: " + classes.size());
        for (Class<?> clazz : classes) {
            System.out.println(clazz.getName());
        }
    }
}
