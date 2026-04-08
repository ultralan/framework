"""
统一执行入口 & HTML 报告生成
运行方式：cd test && python main.py
"""
import pytest
import os
from datetime import datetime

if __name__ == "__main__":
    out_dir = os.path.join(os.path.dirname(__file__), "out")
    os.makedirs(out_dir, exist_ok=True)

    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    report = os.path.join(out_dir, f"report_{timestamp}.html")

    exit_code = pytest.main([
        os.path.dirname(__file__),
        "-v",
        "--tb=short",
        f"--html={report}",
        "--self-contained-html",
    ])

    print(f"\n{'='*50}")
    print(f"测试报告已生成: {report}")
    print(f"{'='*50}")
    raise SystemExit(exit_code)
