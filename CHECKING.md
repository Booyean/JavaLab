# 练习检查程序说明书

## 命令入口

在含有 `check.ps1` 的课程根目录执行。Windows PowerShell 的进程级 ExecutionPolicy 参数仅作用于此次脚本启动。其他操作系统可通过已安装的 PowerShell 7 运行 `pwsh -File ./check.ps1 01`；本教材实际验证使用 Windows 和 JDK 25。

|命令|参与编译的实现|用途|
|---|---|---|
|`powershell -ExecutionPolicy Bypass -File .\check.ps1 04`|E04 使用你的 Reports，其他章节用参考依赖|隔离当前题的错误，可以跳章|
|`powershell -ExecutionPolicy Bypass -File .\check.ps1 all`|八题全部使用学生实现|验证真实组合，适合最后验收|
|`powershell -ExecutionPolicy Bypass -File .\check.ps1 all -Reference`|八题全部使用参考实现|核对环境与题目基准|
|`powershell -ExecutionPolicy Bypass -File .\workshop\run.ps1`|学生实现加演示账本|观察完整业务过程|
|`java demos/Demo04.java`|正文示例，独立于题架|用 Java 源文件启动模式运行一章演示|

检查器先创建独立的临时编译目录，再执行 `javac --release 25 -encoding UTF-8 -d ...`。其中 `--release 25` 把语言和标准 API 目标定为 Java 25，`-d` 选择存放 class 文件的目录。随后 `java -cp ... lab.CourseChecks` 通过包名运行本次编译的类。每次执行都重新编译，旧的 IDEA 构建文件不会影响结果。脚本结束时清理本次构建目录，E05 的测试文件也在临时目录创建。

## 怎样读出错信息

首次执行 E01 时，题架会抛 `UnsupportedOperationException: TODO`。它标记了待实现位置，失败是练习的初始状态。若出现 `expected <B> but got <A>`，左侧是契约期望，右侧是方法实际返回值。若出现 `missing exception`，表示本该拒绝某项操作，程序却正常返回。数字汇总是通过或失败的**测试组数**，每组可以包含多次断言。

正常运行时脚本返回 0 表示本次检查全部通过，1 表示行为用例失败，2 表示编译失败。PowerShell 中 `$LASTEXITCODE` 可查看刚执行完的外部进程退出码。若在启动阶段提示找不到 javac，请先检查 `Get-Command javac`；若提示不支持 release 25，请检查 `javac -version`。编译失败时先看第一条含源码行号的诊断。程序意外死循环可按 Ctrl+C 中断。

单题通过但总检查失败时，先在失败章节查依赖。比如 E08 单题使用参考的金额和状态实现，总检查会使用学生自己的 Fees 和 Loan。包、类名、方法签名是程序间的契约，改动后会在编译阶段被发现。所有用例均可读，也可以用其他满足契约的实现通过。

## 检查能证明什么

并发测试同时提交 64 次抢占，再核对唯一胜者；线程调度不可枚举，因此仍需检查正确性是否建立在原子操作上。内存账本测试覆盖重复归还、错误参数、版本冲突和收费边界。真数据库的事务隔离、进程崩溃后的恢复以及吞吐，需有相应环境和故障注入才能验证。教师可查阅[检查源码](checks/lab/CourseChecks.java)和[参考实现目录](reference/lab)。
