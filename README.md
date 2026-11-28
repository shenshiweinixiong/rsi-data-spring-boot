# rsi-data-spring-boot · OfficeBench 十题后端

这是**可以独立启动的 Spring Boot 2.7.18 / Java 8 案例展示服务**。只包含经人工调整的 10 条配置、对应的历史后测摘要和人工编排结构；不包含 OfficeBench 数据集、隐藏参考答案、模型轨迹、私有教师依赖或数据库。它不是教师项目的原生技能注册/执行服务。`POST /inspect` 只是校验编排图并读取既有节点记录，不会再次执行 OfficeBench，也不会调用付费模型。

## 运行与检查

要求 JDK 8+、Maven 3.6+。在仓库根目录执行：

```bash
mvn test
mvn spring-boot:run
```

访问 `http://127.0.0.1:33477/api/health`，预期 `caseCount: 10`。另可使用 `GET /api/cases`、`GET /api/results`、`GET /api/structure`、`GET /api/cases/1`。使用下方命令复核历史记录（不是重新运行任务）：

```bash
curl -X POST http://127.0.0.1:33477/api/cases/1/inspect -H 'Content-Type: application/json' --data '{"graph":{"nodes":[{"id":"locate","skill":"locate"}]}}'
```

上面的简写图**应返回 400**；必须提交本仓库 `src/main/resources/structure.json` 中的完整 `graph` 才返回 200。也可以通过前端界面的“复核记录”按钮完成此操作。服务仅绑定本机回环地址；若端口占用，可用 `--server.port=33478` 覆盖，并同步修改前端代理配置。

## 十题文件和证据含义

- [人工调整的 case1-10.json](src/main/resources/case1-10.json)：十题真实题号、要求、操作参数、前测失败摘要、人为修正、后测期望及限制。
- [results1-10.json](src/main/resources/results1-10.json)：已发生的后测中状态、8 个节点事件、发生变化的输出文件名和输入/输出摘要；文件中的 `beforePassed` 只表示**未修改原始输入是否满足目标**，绝不表示无技能模型的评分。
- [structure.json](src/main/resources/structure.json)：人工制定的八节点九边图；文件/表格分支按题型选择，只读校验并行，最后汇合提交。

记录来自既有的本机 Next HTTP 代理→Spring 类覆盖→Python 技能桥接后测；本仓库将其提炼成可复核的脱敏摘要。模型失败的依据是另外的无技能前测，前测原始记录及 OfficeBench 文件没有上传。因此**克隆此仓库可以启动和检查十题记录，但不能单独重跑 OfficeBench 原始任务或完整官方评分**；摘要哈希也不能替代原始产物的独立复验。十题是事后挑选的典型案例，不能据此推算随机任务通过率。

| 序号 | OfficeBench | 失败和人工调整 | 历史后测及解释 |
|---|---|---|---|
| 1 | 1-3/2 | 模型把副本放在根目录；人明确写入 `data/temp.xlsx`，保留原件 | 后测通过，副本与源文件字节一致；失败由输出路径造成。 |
| 2 | 1-4/2 | 奖金任务遗漏追加行；人锁定第 5 行及 `annual bonus` | 后测通过，A5 为 annual bonus，B5 为 50000。 |
| 3 | 1-4/3 | 模型把 `utilities fee` 缩写；人保留完整字段 | 后测通过，A5 为 utilities fee，B5 为 300。 |
| 4 | 1-5/2 | 无技能计算得 133333，与目标 1095 不符；人按年薪总额 400000÷365 向下取整 | 后测通过，B5 为 1095；**分项为年薪是人工假设**，原题单位不明确。 |
| 5 | 1-11/0 | 原失败在指定 `data/` 路径缺少排序表；人按 midterm1 数值降序排序整行 | 后测通过，`data/sorted_score.xlsx` 与宿主机参考活动工作表双向单元格值一致，不代表格式完全相同。 |
| 6 | 1-11/1 | 两个期中表输出到根目录；人固定 `data/midterm1.xlsx` 和 `data/midterm2.xlsx` | 后测通过，两个文件均与宿主机参考活动工作表双向值一致；不声称格式完全一致。 |
| 7 | 1-12/0 | 无技能没有生成 `data/answer.txt`；人按唯一学号统计名册 | 后测通过，9 人中 Senior 2 人，源文件未改动。 |
| 8 | 1-13/2 | 无技能没有生成答案文件；人分别识别 CS/MATH 门数并比阈值 | 后测通过，CS 5<8、MATH 5≥5，回答 No。 |
| 9 | 1-18/1 | 无技能未生成邀请 PDF；人从原演出海报提取艺人、日期、时间、地址和链接 | 后测通过，PDF 可检索且语义守卫包含关键信息；原生评分本身只检查文件存在。 |
| 10 | 1-23/0 | 无技能没有生成指定答案；人按 Cixarim 定位 HW1/HW2/HW3 | 后测通过，58+77+18=153，写入 `data/answer.txt`。 |

前端独立仓库：<https://github.com/shenshiweinixiong/rsi-data-platform>。服务使用公共 Maven Central 依赖，启动不需要 MySQL、Eureka、教师原仓库或 Python 环境。
