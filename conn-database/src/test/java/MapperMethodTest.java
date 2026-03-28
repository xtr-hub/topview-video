import com.topview.binding.MapperMethod;
import com.topview.annotation.*;

import java.lang.reflect.Method;

public class MapperMethodTest {

    @Mapper
    interface TMapper {
        @Select("SELECT * FROM t WHERE id = #{id}")
        @Options(useGeneratedKeys = true, keyProperty = "id")
        Object findById(@Param("id") Long id);
    }

    public static void main(String[] args) throws Exception {
        Method m = TMapper.class.getMethod("findById", Long.class);
        MapperMethod mm = new MapperMethod(m);

        System.out.println("name: " + mm.getName());
        System.out.println("type: " + mm.getType());
        System.out.println("sql: " + mm.getSql());
        System.out.println("returnType: " + mm.getReturnType());
        System.out.println("options: " + mm.getOptions());
        //System.out.println("options.useGeneratedKeys: " + mm.getOptions().useGeneratedKeys());
    }
}
