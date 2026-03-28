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
                injectConstructors((TypeElement) element);
                injectGettersAndSetters((TypeElement) element);
            } catch (ProcessorException e) {
                throw new ProcessorException("处理过程出错");
            }
        }

        return true;
    }

    //注入构造方法：无参构造和全参构造
    private void injectConstructors(TypeElement element) throws ProcessorException {
        JCTree.JCClassDecl classDecl = (JCTree.JCClassDecl) elementUtils.getTree(element);
            
        // 收集所有非静态、非 final 的字段
        List<JCTree.JCVariableDecl> params = List.nil();
        for (Element enclosedElement : element.getEnclosedElements()) {
            if (!enclosedElement.getKind().equals(ElementKind.FIELD)) {
                continue;
            }
            VariableElement field = (VariableElement) enclosedElement;
            Set<Modifier> modifiers = field.getModifiers();
            if (modifiers.contains(Modifier.STATIC) || modifiers.contains(Modifier.FINAL)) {
                continue;
            }
            // 为全参构造准备参数
            JCTree.JCVariableDecl param = treeMaker.VarDef(
                    treeMaker.Modifiers(Flags.PARAMETER),
                    names.fromString(field.getSimpleName().toString()),
                    typeMirrorToJCExpression(field.asType()),
                    null
            );
            params = params.append(param);
        }
            
        // 1. 注入无参构造方法（如果没有的话）
        injectNoArgsConstructor(classDecl);
            
        // 2. 注入全参构造方法，目前还在调试中
        //injectAllArgsConstructor(classDecl, params);
    }
        
    // 注入无参构造方法
    private void injectNoArgsConstructor(JCTree.JCClassDecl classDecl) {
        // 检查是否已经存在无参构造方法
        boolean hasNoArgsConstructor = false;
        for (JCTree member : classDecl.defs) {
            if (member instanceof JCTree.JCMethodDecl) {
                JCTree.JCMethodDecl method = (JCTree.JCMethodDecl) member;
                if (method.name.toString().equals("<init>") && method.params.isEmpty()) {
                    hasNoArgsConstructor = true;
                    break;
                }
            }
        }
            
        // 如果已经有无参构造，就不再添加
        if (hasNoArgsConstructor) {
            return;
        }
            
        // 创建空的构造方法体
        JCTree.JCBlock body = treeMaker.Block(0, List.nil());
            
        // 创建构造方法
        JCTree.JCMethodDecl constructor = treeMaker.MethodDef(
                treeMaker.Modifiers(Flags.PUBLIC),//权限修饰符
                names.fromString("<init>"),//构造方法名固定为<init>
                null, // 构造方法没有返回类型
                List.nil(),//泛型参数
                List.nil(),//参数数组
                List.nil(),//异常
                body,//方法体
                null
        );
            
        // 添加到类中
        classDecl.defs = classDecl.defs.prepend(constructor);
    }
        
    // 注入全参构造方法
    private void injectAllArgsConstructor(JCTree.JCClassDecl classDecl, List<JCTree.JCVariableDecl> params) {
        // 构建方法体：this.field = field;
        List<JCTree.JCStatement> statements = List.nil();
            
        for (JCTree.JCVariableDecl param : params) {
            // 左边：this.field
            JCTree.JCExpression leftExpr = treeMaker.Select(
                    treeMaker.Ident(names.fromString("this")),
                    param.name
            );
            // 右边：field (参数)
            JCTree.JCExpression rightExpr = treeMaker.Ident(param.name);
            // 赋值语句：this.field = field;
            JCTree.JCStatement assignStmt = treeMaker.Exec(
                    treeMaker.Assign(leftExpr, rightExpr)
            );
            statements = statements.append(assignStmt);
        }
            
        // 创建方法体
        JCTree.JCBlock body = treeMaker.Block(0, statements);
            
        // 创建构造方法
        JCTree.JCMethodDecl constructor = treeMaker.MethodDef(
                treeMaker.Modifiers(Flags.PUBLIC),//权限修饰符
                names.fromString("<init>"),//构造方法名
                null, // 构造方法没有返回类型
                List.nil(),//泛型参数
                params,//参数数组
                List.nil(),//异常
                body,//方法体
                null
        );
            
        // 添加到类中（放在无参构造之后）
        classDecl.defs = classDecl.defs.prepend(constructor);
    }
        
    //处理的方法，直接修改 AST 树，这样虽然很不安全，但是 lombok 就是这么做的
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
        javax.lang.model.type.TypeKind kind = type.getKind();
        
        // 1. 处理基本类型 (8 种)
        if (kind.isPrimitive()) {
            return switch (kind) {
                case INT -> treeMaker.TypeIdent(TypeTag.INT);
                case LONG -> treeMaker.TypeIdent(TypeTag.LONG);
                case SHORT -> treeMaker.TypeIdent(TypeTag.SHORT);
                case BYTE -> treeMaker.TypeIdent(TypeTag.BYTE);
                case CHAR -> treeMaker.TypeIdent(TypeTag.CHAR);
                case FLOAT -> treeMaker.TypeIdent(TypeTag.FLOAT);
                case DOUBLE -> treeMaker.TypeIdent(TypeTag.DOUBLE);
                case BOOLEAN -> treeMaker.TypeIdent(TypeTag.BOOLEAN);
                default -> treeMaker.TypeIdent(TypeTag.NONE);
            };
        }
        
        // 2. 处理数组类型
        if (kind == javax.lang.model.type.TypeKind.ARRAY) {
            javax.lang.model.type.ArrayType arrayType = (javax.lang.model.type.ArrayType) type;
            JCTree.JCExpression elemType = typeMirrorToJCExpression(arrayType.getComponentType());
            return treeMaker.TypeArray(elemType);
        }
        
        // 3. 处理引用类型（包括 java.lang.Integer, String, List<T> 等）
        if (type instanceof javax.lang.model.type.DeclaredType declaredType) {
            javax.lang.model.element.TypeElement typeElement = 
                (javax.lang.model.element.TypeElement) declaredType.asElement();
            String qualifiedName = typeElement.getQualifiedName().toString();
            
            // 检查是否有类型参数（泛型）
            if (!declaredType.getTypeArguments().isEmpty()) {
                List<JCTree.JCExpression> typeArgs = List.nil();
                for (TypeMirror typeArg : declaredType.getTypeArguments()) {
                    typeArgs = typeArgs.append(typeMirrorToJCExpression(typeArg));
                }
                JCTree.JCExpression baseType = createQualifiedIdent(qualifiedName);
                return treeMaker.TypeApply(baseType, typeArgs);
            } else {
                return createQualifiedIdent(qualifiedName);
            }
        }
        
        // 4. 处理类型变量（泛型参数 T, E 等）
        if (type instanceof javax.lang.model.type.TypeVariable typeVariable) {
            javax.lang.model.element.TypeParameterElement param = 
                (javax.lang.model.element.TypeParameterElement) typeVariable.asElement();
            return treeMaker.Ident(names.fromString(param.getSimpleName().toString()));
        }
        
        // 5. 处理通配符类型（? extends T, ? super T）- 简化处理
        if (type instanceof javax.lang.model.type.WildcardType wildcardType) {
            TypeMirror extendsBound = wildcardType.getExtendsBound();
            if (extendsBound != null) {
                // ? extends T - 返回上界类型
                return typeMirrorToJCExpression(extendsBound);
            }
            TypeMirror superBound = wildcardType.getSuperBound();
            if (superBound != null) {
                // ? super T - 返回下界类型
                return typeMirrorToJCExpression(superBound);
            }
            // ? - 返回 Object
            return createQualifiedIdent("java.lang.Object");
        }
        
        // 6. 处理 void 类型
        if (kind == javax.lang.model.type.TypeKind.VOID) {
            return treeMaker.TypeIdent(TypeTag.VOID);
        }
        
        // 7. 处理 NULL 类型
        if (kind == javax.lang.model.type.TypeKind.NULL) {
            return treeMaker.TypeIdent(TypeTag.BOT);
        }
        
        // 8. 处理交集类型（T extends A & B）
        if (type instanceof javax.lang.model.type.IntersectionType intersectionType) {
            // 返回第一个边界类型（简化处理）
            return typeMirrorToJCExpression(intersectionType.getBounds().get(0));
        }
        
        // 9. 处理错误类型（类型解析失败）
        if (kind == javax.lang.model.type.TypeKind.ERROR) {
            // 回退到字符串解析
            return treeMaker.Ident(names.fromString(type.toString()));
        }
        
        // 10. 默认回退：尝试用 toString() 解析
        String typeName = type.toString();
        return treeMaker.Ident(names.fromString(typeName));
    }
    
    // 创建完全限定名的标识符（如 java.lang.Integer）
    private JCTree.JCExpression createQualifiedIdent(String qualifiedName) {
        String[] parts = qualifiedName.split("\\.");
        JCTree.JCExpression expr = treeMaker.Ident(names.fromString(parts[0]));
        for (int i = 1; i < parts.length; i++) {
            expr = treeMaker.Select(expr, names.fromString(parts[i]));
        }
        return expr;
    }

}
