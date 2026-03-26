package com.topview.processor;

import com.sun.tools.javac.code.Flags;
import com.sun.tools.javac.code.TypeTag;
import com.sun.tools.javac.model.JavacElements;
import com.sun.tools.javac.processing.JavacProcessingEnvironment;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.tree.TreeMaker;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.Names;
import com.topview.annotation.MyData;
import com.topview.exception.ProcessorException;

import javax.annotation.processing.*;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.*;
import javax.lang.model.type.TypeMirror;
import java.util.Set;

//燃尽了,第一次尝试写这么底层的东西
@SupportedAnnotationTypes("com.topview.annotation.MyData")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
public class MyDataProcessor extends AbstractProcessor {

    public static final String GETTER_STRING = "get";
    public static final String SETTER_STRING = "set";
    private TreeMaker treeMaker;
    private Names names;
    private JavacElements elementUtils;

    //初始化获取一些工具
    @Override
    public synchronized void init(ProcessingEnvironment processingEnv) {
        super.init(processingEnv);
        Context context = ((JavacProcessingEnvironment) processingEnv)
                .getContext();
        treeMaker = TreeMaker.instance(context);
        names = Names.instance(context);
        elementUtils = (JavacElements) processingEnv.getElementUtils();
    }

    //编译前会调用这个处理方法
    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        //获取被注解的元素
        Set<? extends Element> elements = roundEnv.getElementsAnnotatedWith(MyData.class);
        //处理元素，这里的元素是javabean类
        for (Element element : elements) {
            //如果注释标在了非类上，那就跳过不处理
            if (!element.getKind().equals(ElementKind.CLASS)) continue;
            //插入方法
            try {
                injectGettersAndSetters((TypeElement) element);
            } catch (ProcessorException e) {
                throw new ProcessorException("处理过程出错");
            }
        }

        return true;
    }

    //处理的方法,直接修改AST树，这样虽然很不安全，但是lombok就是这么做的
    private void injectGettersAndSetters(TypeElement element) throws ProcessorException {
        //获取类的AST节点,这个代表类的底层结构
        JCTree.JCClassDecl classDecl = (JCTree.JCClassDecl) elementUtils.getTree(element);
        //获取所有私有字段
        for (Element enclosedElement : element.getEnclosedElements()) {
            if (!enclosedElement.getKind().equals(ElementKind.FIELD)) {
                //如果获取的子元素不是字段就跳过
                continue;
            }
            //强转为字段元素
            VariableElement field = (VariableElement) enclosedElement;
            //跳过静态和final字段
            Set<Modifier> modifiers = field.getModifiers();
            if (modifiers.contains(Modifier.STATIC) || modifiers.contains(Modifier.FINAL)) {
                continue;
            }
            injectGetter(classDecl, field);
            injectSetter(classDecl, field);
        }
    }

    //注入getter方法
    private void injectGetter(JCTree.JCClassDecl classDecl, VariableElement field) {
        //获取字段名
        String fieldName = field.getSimpleName().toString();
        //先拼出方法名
        String methodName = GETTER_STRING + capitalize(fieldName);

        //方法体
        JCTree.JCExpression returnExpr = treeMaker.Select(treeMaker.Ident(names.fromString("this")), names.fromString(fieldName));
        JCTree.JCStatement returnStmt = treeMaker.Return(returnExpr);
        JCTree.JCBlock body = treeMaker.Block(0, List.of(returnStmt));

        //创建方法
        JCTree.JCMethodDecl getter = treeMaker.MethodDef(
                treeMaker.Modifiers(Flags.PUBLIC),//权限修饰符
                names.fromString(methodName),//方法名
                typeMirrorToJCExpression(field.asType()), //返回类型
                List.nil(),//参数类型数组
                List.nil(),//参数数组
                List.nil(),//异常
                body,//方法体
                null
        );

        //添加回类中,这里defs是类的成员
        classDecl.defs = classDecl.defs.append(getter);
    }

    //注入setter方法
    private void injectSetter(JCTree.JCClassDecl classDecl, VariableElement field) {
        //方法名字
        String fieldName = field.getSimpleName().toString();
        String methodName = SETTER_STRING + capitalize(fieldName);

        // 创建参数：(Type fieldName)
        JCTree.JCVariableDecl param = treeMaker.VarDef(
                treeMaker.Modifiers(Flags.PARAMETER),
                names.fromString(fieldName),
                typeMirrorToJCExpression(field.asType()),
                null
        );

        //左边的this.name
        JCTree.JCExpression leftExpr = treeMaker.Select(
                treeMaker.Ident(names.fromString("this")),
                names.fromString(fieldName)
        );
        //右边的name
        JCTree.JCExpression rightExpr = treeMaker.Ident(names.fromString(fieldName));
        //方法体
        JCTree.JCStatement assignStmt = treeMaker.Exec(
                //赋值语句
                treeMaker.Assign(leftExpr, rightExpr)
        );
        JCTree.JCBlock body = treeMaker.Block(0, List.of(assignStmt));

        //创建方法
        JCTree.JCMethodDecl getter = treeMaker.MethodDef(
                treeMaker.Modifiers(Flags.PUBLIC),//权限修饰符
                names.fromString(methodName),//方法名
                treeMaker.TypeIdent(TypeTag.VOID), //返回类型
                List.nil(),//参数类型数组
                List.of(param),//参数数组
                List.nil(),//异常
                body,//方法体
                null
        );

        classDecl.defs = classDecl.defs.append(getter);

    }

    //首字母大写方法
    private String capitalize(String str) {
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }

    private JCTree.JCExpression typeMirrorToJCExpression(TypeMirror type) {
        String typeName = type.toString();
        return treeMaker.Ident(names.fromString(typeName));
    }

}
