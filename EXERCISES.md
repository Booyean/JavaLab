# 练习索引与验收清单

从课程根目录运行 `powershell -ExecutionPolicy Bypass -File .\check.ps1 章节号`。只编辑下表的学生文件。若要自测某个反例，可以另写临时 main，或者阅读 [CourseChecks.java](checks/lab/CourseChecks.java) 中对应编号的检查。

|作业|学生文件|本题主要依赖|交付行为|
|---|---|---|---|
|[E01 题面](book/01.md)|[AssetId.java](src/lab/AssetId.java)|无|规范化、拒绝坏编号、相等键能查到|
|[E02 题面](book/02.md)|[Loan.java](src/lab/Loan.java)|E01|合法状态转移，保留旧快照|
|[E03 题面](book/03.md)|[Reception.java](src/lab/Reception.java)|E01、E02、LoanLookup|区分不存在、已归还、查询故障|
|[E04 题面](book/04.md)|[Reports.java](src/lab/Reports.java)|E01、E02|严格截止、去重、排序、只读结果|
|[E05 题面](book/05.md)|[Manifest.java](src/lab/Manifest.java)|E01|按行读取，失败保留行号和 cause|
|[E06 题面](book/06.md)|[Claims.java](src/lab/Claims.java)|E01|同时竞争唯一获胜，旧令牌无法释放新占用|
|[E07 题面](book/07.md)|[Fees.java](src/lab/Fees.java)|无|纳秒边界与最终两位金额可复算|
|[E08 题面](book/08.md)|[ReturnDesk.java](src/lab/ReturnDesk.java)|E01、E02、E03、E07、Ledger|重放和冲突不多收一笔费用|

## 综合验收

运行 `powershell -ExecutionPolicy Bypass -File .\check.ps1 all`，再运行 `powershell -ExecutionPolicy Bypass -File .\workshop\run.ps1`。观察同一个设备编号从导入一直流经归还、计费和催还清单的变化。[综合演示源码](workshop/lab/DeskWalkthrough.java)

个人复盘可选一条失败路径，给出最小输入、预期结果、负责该规则的类，以及把程序部署为两个实例时还缺哪项保证。例如 E06 的公开测试检查单进程单键占用，数据库并发控制需要另外验证。

## 讲评建议

每题可从三方面讲评：接口行为及边界用例占一半，是否能说明规则所属对象和失败语义占三成，用自己的反例演示问题占两成。自动程序给出行为检查结果；后两项适合代码走读。
