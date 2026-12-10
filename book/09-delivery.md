# 工程交付实训：从清单到收据

管理员拿来一份三个条目的清单，第一行和第三行是同一台设备的两种拼写。上午八点开借，九点整进入催还列表，九点过一纳秒归还示波器。单价 1.005，按开始的小时数计费。先写下设备总数、归还金额和结束后的催还名单，再运行。

```powershell
powershell -ExecutionPolicy Bypass -File .\workshop\run.ps1 -Reference
```

完成所有题后去掉 `-Reference` 即可换成你的实现。入口和清单在 [DeskWalkthrough.java](../workshop/lab/DeskWalkthrough.java) 与 [manifest.txt](../workshop/manifest.txt)。预期结果如下。

```text
Before return: [AssetId[value=METER-2], AssetId[value=SCOPE-7]]
Charged: 2.01
After return: [AssetId[value=METER-2]]
Receipts: [2.01]
```

## 沿一笔业务读源码

从 `Manifest.read` 开始跟踪。同一个 record 值可以成为 Map 的同一个键，第三行的 claim 返回 false，于是系统只建立两份借用。Reports 用截止时刻取出两条当时尚未结束的快照。演示账本的 snapshot 方法复制容器，Loan 和 AssetId 又具有不可变状态，调用方持有的旧列表就能继续代表原来的读数。

ReturnDesk 的时钟固定在九点后一纳秒，收费时两个已开始的小时各计 1.005。账本确认旧快照仍是当前对象后，在同一个临界区更新快照并附加收据。`synchronized` 实例方法在执行时持有接收者的监视器；同一个账本上也使用这把锁读取，其他调用者不会从中途看到半次提交。完成后再次取快照，SCOPE-7 已经退出催还列表。演示随后释放认领。这处释放与记账发生在两个组件里，部署成多实例时应设计成同一持久化事务内的状态转移，或设计可重放的后续动作。

## 设计评审：如果改用关系数据库

给每笔租借安排独立的 loan_id，编号只标识设备。归还接口持有读到的 version，事务内执行条件更新。下段 SQL 示意 JDBC 预编译语句的参数位置，问号按出现顺序绑定。使用的数据库需要另外建立表、索引和约束。

```sql
UPDATE loan
   SET returned_at = ?, version = version + 1
 WHERE loan_id = ? AND version = ? AND returned_at IS NULL
```

影响零行时回滚并报告冲突。影响一行后在同一连接插入收据，收据表对 loan_id 设置唯一约束，然后提交。失败时回滚整个事务。JDBC 默认可能启用自动提交，适配器必须明确事务边界。数据库精度还要能表达约定的归还时间；若只支持微秒，应提前规定精度转换，并用转换后的同一时间计算和登记。当前内存演示不提供重启恢复；数据库适配器的发布验收要新增真实数据库的契约测试。[JDBC 事务说明](https://docs.oracle.com/javase/tutorial/jdbc/basics/transactions.html)

|上线前要验证的情形|预期的可观察结果|
|---|---|
|两个连接同时提交同一版本|只出现一条已提交的收据，另一方收到冲突|
|更新状态成功，插入收据失败|回滚后借用仍处于开放状态|
|服务已提交，响应在网络中丢失|重试不会重复扣费；是否返回原收据按产品契约执行|
|多个实例争用同一台设备|共享存储执行唯一性或版本条件，单 JVM 的锁只负责本进程|

## 在 IDEA 中看见动态调用

在 ReturnDesk 的 `ledger.commit(...)` 行打断点，在 IDEA 调试运行综合入口（需把 workshop 下包含 lab 的目录也设为源码根，并将清单路径作为唯一程序参数）。观察变量的声明类型 Ledger 和实际类型 LocalLedger。单步进入，运行时会选择实际类实现的 commit。返回后比较 expected 和 closed 的 end 值。这里同时出现了静态类型检查、接口多态、引用和封装；每项机制都对应一条可观察的业务约束。

## 项目交付题

给管理员写一页运行说明，列出版本、启动命令、一组可复现的输入输出以及失败时看哪条诊断。再选一个产品变更做设计评审：假设财务要求同一归还请求的网络重试能读回旧收据，指出要持久化什么、哪个接口要改、哪个事务要写入请求标识，以及应新增的两个测试。该开放题由代码走读与方案答辩验收。
