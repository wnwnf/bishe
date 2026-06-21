# -*- coding: utf-8 -*-
from docx import Document

doc = Document()
doc.add_paragraph('资源受限任务调度展示系统 技术报告 中文版本')
doc.save('技术报告_中文版.docx')
print('ok')
