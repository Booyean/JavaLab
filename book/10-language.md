# 语言拆解手册：读懂接口、类型和执行方式

阅读时可以先打开 [LoanLookup](../src/lab/LoanLookup.java)、[Loan](../src/lab/Loan.java) 与 [Ledger](../src/lab/Ledger.java)，对照三种声明。Java 在不同位置重复使用括号、尖括号、点和箭头。先辨认它们所在的位置，往往比单独记标点更能读懂程序。

## 一行方法签名为什么能表达交付契约

```java
public static List<AssetId> read(Path path) throws IOException
```

从中间的 `read` 向两边读。圆括号里声明调用方必须提供什么，这里是一条路径；方法名前面是成功时得到的类型，尖括号把 List 的元素类型确定为 AssetId；`throws` 列出调用方需要考虑的受检失败。最左侧 `public` 允许其他包访问公开类的此项成员，`static` 说明这个操作属于类。实际调用 `Manifest.read(path)` 的圆括号里填入的是实参。保存、规范化和读取分别由不同边界承担，所以签名中不需要传入整套前台应用。

同样的签名还能隐藏不该泄露的细节。路径的具体文件系统和内部选择的可变容器都没有出现在返回类型中。另一方面，是否保序、是否允许重复、错误报告是否带行号，无法仅由该签名推知；这些约定是正文和测试不可缺少的部分。

## 从 Python 转过来时值得追问的语法

|代码位置|语义及对工程设计的影响|
|---|---|
|`package lab;`、`import java.time.Instant;`|前者指定类型所在的包；后者让当前文件能用短名 Instant。import 不负责下载安装依赖。类的全名与运行时 classpath 一起决定如何找到字节码。|
|`new Loan(...)` 与 `Loan.open(...)`|new 启动对象构造，私有构造器把调用限制在类的可访问范围。公开命名工厂可以集中入口验证，并为操作起业务名称。|
|`this.asset` 与 `asset()`|this 引用当前实例，点号选择成员。括号表示调用方法。record 的访问器默认使用组件名字，普通类可以手动公开相同风格的 API。|
|`private final`|private 管可见性，final 字段经初始化后不能重新赋值。引用指向的对象能否变化由对象本身决定。可变数组放进 record 时尤其需要审查输入和输出两端的复制。|
|`implements Ledger` 与 `Ledger extends LoanLookup`|类承诺实现接口，子接口继承父接口行为。调用方可以把前者当成 Ledger，也可以把 Ledger 当成 LoanLookup。编译器会检查待实现的方法。|
|`@FunctionalInterface`|注解请编译器验证接口满足函数式接口规则。lambda 可以被赋给这个目标类型；如果再加不兼容的第二个抽象方法，编译会指出设计冲突。|
|`<K, V>`、`<>` 与 `var`|前者描述泛型参数，菱形由上下文推断构造器使用的类型实参。var 在可推断的局部变量声明中省略显式类型名，变量的静态类型在编译期就确定了。|
|`() -> expr`、`row -> expr`、`Loan::asset`|前两个是零参数和单参数 lambda，最后一个是方法引用。它们的含义取决于目标函数式接口。在 map 中 Loan::asset 相当于接收 Loan 再调用其 asset()。|
|`try (...) { ... }` 与 `catch (... e)`|圆括号里的资源由该 try 负责关闭；catch 匹配异常类型并绑定局部变量 e。只捕获能增加上下文或能恢复的失败，保存 cause 让上游保有诊断信息。|
|`==`、`equals`、`compareTo`|对对象，== 比较引用身份，equals 的语义由类型定义。compareTo 比较排序次序。值键、实体快照版本、货币数值各有不同的同一性要求。|
|`null` 与 `Optional.empty()`|null 是可赋给引用类型的空引用。Optional 是对象，用公开方法表示查找结果缺席；适合由返回类型提醒调用者处理缺席。|

## 泛型为何会阻止一段看起来合理的赋值

假设已经有 `List<String>`。如果 Java 允许把它赋给 `List<Object>`，持有后一个变量的人就能往同一列表写入 Integer。原调用者下一次以 String 取值便会失败。Java 的泛型集合会在编译时拒绝这种赋值。若只想遍历不同类型，可以声明 `List<?>`，这里的问号代表某个未知元素类型。

在库接口中，`Collection<? extends Number>` 可以接受多种 Number 子类型的集合。取出元素时能把它当作 Number 使用，但不能安全地写入任意 Integer，因为实际元素类型可能是 Double。反过来，`Collection<? super Integer>` 能接收 Integer，因为实际类型至少容纳它。先确认方法从集合读什么、写什么，再决定是否需要通配符。E04 的输入明确是 Loan，固定元素类型已经足够。

## 看一次真实的动态分派

把课程复制到自己的学习目录，在课程根目录执行以下命令。它们只把接口和前台相关的参考字节码放到一个新建的临时目录。

```powershell
$inspectDir = Join-Path $env:TEMP ("java-bytecode-" + [guid]::NewGuid())
New-Item -ItemType Directory -Path $inspectDir | Out-Null
javac --release 25 -d $inspectDir reference/lab/AssetId.java reference/lab/Loan.java src/lab/LoanLookup.java reference/lab/Reception.java
javap -classpath $inspectDir -c -p lab.Reception
```

`javac` 检查类型并输出 class 文件。`javap -c` 显示字节码指令，`-p` 也展示私有成员。找到调用 LoanLookup.find 的 `invokeinterface`。编译时，前台只需要知道查询签名；运行时，传入的实际实现决定怎么完成查询。再找到 Optional 的 `orElseThrow`，它是另一次方法调用。JVM 可以进一步解释执行或即时编译热点代码，字节码不能直接告诉你某次线上请求花了多久。真实性能判断需要代表性负载和测量。

## 何时值得引入继承

这里的两种替换需求不同。增加数据库查询方式只需新增实现 LoanLookup 的适配器；改变收费口径影响 Fees 的计算规则。如果把“数据库前台”“收费前台”“带折扣的数据库前台”都做成 Reception 的派生类，数据来源和业务策略会彼此耦合。把依赖作为构造参数能独立替换它们。只有当子类型能满足调用者对父类型的全部行为契约时，继承才提供可靠的多态。例如，普通归还成功后必须能读到收据，一个默默丢弃收据的 Ledger 即使通过编译，也违反接口契约。
