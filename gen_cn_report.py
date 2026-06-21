# -*- coding: utf-8 -*-
from docx import Document
from docx.shared import Pt
from docx.oxml.ns import qn
from datetime import datetime

out_file = '技术报告_中文版.docx'

doc = Document()
style = doc.styles['Normal']
style.font.name = 'Times New Roman'
style._element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
style.font.size = Pt(12)

doc.add_heading('资源受限任务调度展示系统技术报告', 0)
doc.add_paragraph(f'日期：{datetime.now().strftime("%Y-%m-%d")}')
doc.add_paragraph('')

doc.add_heading('摘 要', level=1)
doc.add_paragraph(
    '本报告围绕“设备环境定义—任务参数定义—执行规划求解—规划分析—运行状态回放—历史任务查询与复用”闭环流程，'
    '给出资源受限任务调度展示系统的完整技术方案。系统采用前后端分离架构：前端基于 Vue3 + Vite，后端基于 '
    'Spring Boot 3 + JPA + MySQL。调度核心采用可解释建模方法，以任务依赖图（DAG）为主线，叠加设备互斥约束、'
    '机械手容量约束、供料节拍约束，并支持 makespan、flowtime、cost 三类目标函数。报告同时说明接口语义统一、'
    '前端模块化拆分、历史数据容错、测试验证与后续优化方向。'
)
doc.add_paragraph('关键词：资源受限调度；DAG；拓扑排序；多工件扩展；前后端分离；系统工程')

doc.add_heading('第1章 研究背景与目标', level=1)
doc.add_paragraph(
    '传统教学型调度系统往往存在“算法黑箱、流程不闭环、接口不一致、错误语义不明确”等问题。'
    '本项目目标是在工程可落地前提下，实现可解释、可回放、可复用、可测试的调度展示系统。'
)

doc.add_heading('1.1 研究问题定义', level=2)
for item in [
    '任务层面：任务存在前后依赖关系，需满足工艺顺序。',
    '资源层面：设备不可并发冲突，机器人容量有限，供料存在节拍限制。',
    '目标层面：在约束可行前提下优化 makespan、flowtime、cost。',
    '展示层面：求解结果必须可视化、可回放、可追踪。'
]:
    doc.add_paragraph(f'• {item}')

doc.add_heading('1.2 本文主要贡献', level=2)
for item in [
    '完成调度核心重构，形成 DAG + 资源约束的一体化求解流程。',
    '统一 API 契约与 HTTP 语义，保留业务响应封装并补充状态码语义。',
    '完成前端模块化拆分，降低 App.vue 耦合，增强鲁棒性。',
    '建立覆盖关键风险的测试用例，支持快速回归验证。'
]:
    doc.add_paragraph(f'• {item}')

doc.add_heading('第2章 系统技术路线图', level=1)
doc.add_paragraph('2.1 总体技术路线图')
doc.add_paragraph(
    '需求分析 -> 数据契约统一 -> 约束建模 -> 调度算法实现 -> 接口语义规范化 -> '
    '前端模块化重构 -> 回放引擎联动 -> 历史查询与相似检索 -> 自动化测试与构建验证'
)

doc.add_paragraph('2.2 分阶段实施路线')
for item in [
    '阶段A：定义输入输出模型（environmentData、parametersData、solution）。',
    '阶段B：实现 DAG 校验与拓扑排序，扩展多工件任务节点。',
    '阶段C：实现资源受限排程与多目标评价。',
    '阶段D：统一控制器路径、文案与状态码语义。',
    '阶段E：前端解耦与容错增强，完成端到端验收。'
]:
    doc.add_paragraph(f'• {item}')

doc.add_heading('第3章 总体框架图与架构设计', level=1)
doc.add_paragraph('3.1 总体框架图（逻辑视图）')
doc.add_paragraph(
    '┌──────────────────────────────────────────────────────────────┐\n'
    '│                        表现层（Vue3）                         │\n'
    '│  设备环境定义 | 任务参数定义 | 执行规划 | 状态回放 | 历史查询   │\n'
    '└───────────────────────┬──────────────────────────────────────┘\n'
    '                        │ HTTP/JSON\n'
    '┌───────────────────────▼──────────────────────────────────────┐\n'
    '│                     接口层（Controller）                      │\n'
    '│ SolverController / HistoryTaskController / UserController     │\n'
    '│ ApiResponse{code,message,data,traceId}                        │\n'
    '└───────────────────────┬──────────────────────────────────────┘\n'
    '                        │ Service\n'
    '┌───────────────────────▼──────────────────────────────────────┐\n'
    '│                    业务层（Scheduling Core）                  │\n'
    '│ DAG校验 + 资源约束排程 + 多目标计算 + 结果封装               │\n'
    '└───────────────────────┬──────────────────────────────────────┘\n'
    '                        │ JPA\n'
    '┌───────────────────────▼──────────────────────────────────────┐\n'
    '│                    持久层（MySQL / H2）                       │\n'
    '│ history_tasks / users                                         │\n'
    '└──────────────────────────────────────────────────────────────┘'
)

doc.add_paragraph('3.2 关键数据流')
for item in [
    '输入流：环境定义 + 参数定义 + 目标函数 + 工件数。',
    '求解流：校验 -> 建图 -> 排程 -> 目标评价 -> 结果输出。',
    '输出流：machines[].tasks[] + feasible + solveTimeMs + constraintCount。',
    '回放流：排程结果映射为运输/加工轨迹并驱动状态机。',
    '历史流：保存、加载、容错解析、相似检索与复用。'
]:
    doc.add_paragraph(f'• {item}')

doc.add_heading('第4章 分章节技术路线图', level=1)
route_map = {
    '4.1 需求分析章节技术路线': [
        '业务流程梳理 -> 用例分解 -> 输入输出边界定义 -> 验收指标制定',
        '重点：形成可闭环、可度量、可验收的系统目标。'
    ],
    '4.2 数据与接口章节技术路线': [
        '实体模型设计 -> 字段约束定义 -> 路径一致性检查 -> HTTP语义映射',
        '重点：契约一致、语义清晰、错误可定位。'
    ],
    '4.3 调度算法章节技术路线': [
        '依赖图构建 -> 环检测 -> 多工件扩展 -> 就绪队列选择 -> 资源受限排程 -> 目标函数计算',
        '重点：真实约束驱动结果差异，避免伪差异。'
    ],
    '4.4 前端工程化章节技术路线': [
        '模块拆分 -> service抽离 -> composable抽离 -> 校验增强 -> 回放联动优化',
        '重点：降低耦合、增强维护性与可测试性。'
    ],
    '4.5 测试验证章节技术路线': [
        '测试用例设计 -> 自动化执行 -> 问题修复 -> 回归验证 -> 结果归档',
        '重点：覆盖关键风险场景。'
    ]
}
for title, lines in route_map.items():
    doc.add_heading(title, level=2)
    for line in lines:
        doc.add_paragraph(f'• {line}')

doc.add_heading('第5章 后端核心技术细节', level=1)
doc.add_heading('5.1 调度模型', level=2)
for item in [
    '节点定义：taskName + workpieceIndex 构成扩展任务节点。',
    '边定义：原始依赖映射到同工件维度扩展图。',
    '设备约束：同设备任务时间区间不可重叠。',
    '机器人约束：基于 capacity 维护并发槽位可用时间。',
    '供料约束：基于 supplyRate 维护 feeder 下一可用时刻。'
]:
    doc.add_paragraph(f'• {item}')

doc.add_heading('5.2 排程过程与可解释性', level=2)
doc.add_paragraph(
    '步骤1：请求完整性校验（空值、重名、非法依赖、环）。\n'
    '步骤2：拓扑排序生成基础可行顺序。\n'
    '步骤3：按工件扩展任务图并初始化资源时间线。\n'
    '步骤4：从就绪集合中按目标函数策略选择任务。\n'
    '步骤5：计算最早开工时间 start=max(前驱完成, 设备可用, 机器人槽位可用, feeder可用)。\n'
    '步骤6：写入设备甘特时间线并更新资源状态。\n'
    '步骤7：统计 makespan/flowtime/cost 及约束计数。'
)

doc.add_heading('5.3 接口语义与安全整改', level=2)
for item in [
    '参数错误返回 HTTP 400。',
    '不可求解业务错误返回 HTTP 422。',
    '系统异常返回 HTTP 500。',
    '保留 ApiResponse 统一包结构，保证前端兼容。',
    'SecurityConfig 升级到 authorizeHttpRequests 写法。',
    '数据库账号密码改为环境变量注入。'
]:
    doc.add_paragraph(f'• {item}')

doc.add_heading('第6章 前端关键技术细节', level=1)
doc.add_heading('6.1 模块化重构路线', level=2)
for item in [
    'services/api.js：统一 API 调用入口。',
    'useExecutionPlanner：组装求解请求并归一化结果结构。',
    'useRuntimeStatus：运行轨迹行构建与状态映射。',
    'useTaskValidation：重名/非法依赖/环路径校验。',
    'useHistoryTasks：逐条解析历史记录并进行相似检索。'
]:
    doc.add_paragraph(f'• {item}')

doc.add_heading('6.2 鲁棒性增强策略', level=2)
for item in [
    '历史记录逐条 try/catch，坏记录跳过并提示。',
    '修复相似度向量中机器人特征缺失问题。',
    '移除 mounted 注入模拟数据，避免掩盖真实问题。',
    '错误提示优先展示后端语义信息，便于定位。'
]:
    doc.add_paragraph(f'• {item}')

doc.add_heading('第7章 测试与结果分析', level=1)
doc.add_heading('7.1 自动化测试', level=2)
for item in [
    '后端 mvn test 通过。',
    '新增测试覆盖：依赖环检测、非法引用、多工件资源互斥、目标函数差异。',
    '前端 npm run build 通过。',
    '示例数据可解析并可上传验证。'
]:
    doc.add_paragraph(f'• {item}')

doc.add_heading('7.2 结果讨论', level=2)
doc.add_paragraph(
    '实验结果表明系统已达到最小可用闭环。调度结果来源于约束求解逻辑，'
    '运行展示与求解结果保持一致。历史数据容错机制可防止单条坏记录影响页面整体可用性。'
)

doc.add_heading('第8章 结论与后续工作', level=1)
for item in [
    '本系统完成了资源受限调度展示的工程化落地。',
    '算法可解释性、接口一致性、前端可维护性和测试完备性均显著提升。',
    '后续可引入更强启发式策略、能耗模型、实时事件驱动回放与性能分析看板。'
]:
    doc.add_paragraph(f'• {item}')

doc.add_heading('参考文献', level=1)
for ref in [
    '[1] Pinedo M. Scheduling: Theory, Algorithms, and Systems.',
    '[2] Brucker P. Scheduling Algorithms.',
    '[3] Spring Boot 3 官方文档。',
    '[4] Vue 3 官方文档。',
    '[5] ISO/IEC/IEEE 12207:2017。'
]:
    doc.add_paragraph(ref)

doc.save(out_file)
print(out_file)
