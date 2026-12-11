"""Dàn các ảnh minh chứng thành hàng SVG dùng được trong README trên GitHub."""

import base64
from html import escape
from pathlib import Path
import struct


ROOT = Path(__file__).resolve().parent.parent
ROW_WIDTH = 1200
GAP = 20
GALLERIES = {
    "cau1-gallery.svg": [
        ("cau1-registration.png", "Đăng ký môn"),
        ("cau1-email.png", "Email"),
        ("cau1-tuition.png", "Học phí"),
        ("cau1-timetable.png", "Thời khóa biểu"),
    ],
    "cau2-gallery.svg": [
        ("cau2-email.png", "Email - IT101"),
        ("cau2-tuition.png", "Học phí - IT102"),
        ("cau2-timetable.png", "Thời khóa biểu - IT103"),
    ],
    "cau3-gallery.svg": [
        ("cau3-rabbitmq.png", "Hàng đợi RabbitMQ"),
        ("cau3-tuition.png", "Học phí sau khi bật lại"),
    ],
    "cau5-gallery.svg": [
        ("cau5-resend.png", "Gửi lại thông báo"),
        ("cau5-tuition.png", "Học phí chống trùng"),
    ],
}


def build_gallery(output_name, items):
    column_width = (ROW_WIDTH - GAP * (len(items) - 1)) / len(items)
    pictures = []
    for filename, caption in items:
        data = (ROOT / "images" / filename).read_bytes()
        if data[:8] != b"\x89PNG\r\n\x1a\n":
            raise ValueError(f"Ảnh không phải PNG: {filename}")
        width, height = struct.unpack(">II", data[16:24])
        pictures.append((data, caption, column_width * height / width))

    image_bottom = max(height for _, _, height in pictures)
    caption_baseline = image_bottom + 34
    canvas_height = caption_baseline + 14
    title = "; ".join(caption for _, caption, _ in pictures)
    lines = [
        '<svg xmlns="http://www.w3.org/2000/svg"',
        f'     width="{ROW_WIDTH}" height="{canvas_height:.2f}"',
        f'     viewBox="0 0 {ROW_WIDTH} {canvas_height:.2f}" role="img" aria-labelledby="title">',
        f"  <title id=\"title\">{escape(title)}</title>",
        "  <style>",
        '    text { font-family: Arial, "Segoe UI", sans-serif; font-size: 22px; fill: #24292f; }',
        "    @media (prefers-color-scheme: dark) { text { fill: #e6edf3; } }",
        "  </style>",
    ]
    for index, (data, caption, height) in enumerate(pictures):
        x = index * (column_width + GAP)
        encoded = base64.b64encode(data).decode("ascii")
        lines.extend([
            f'  <image x="{x:.2f}" y="{image_bottom - height:.2f}"',
            f'         width="{column_width:.2f}" height="{height:.2f}"',
            f'         href="data:image/png;base64,{encoded}"/>',
            f'  <text x="{x + column_width / 2:.2f}" y="{caption_baseline:.2f}"'
            f' text-anchor="middle">{escape(caption)}</text>',
        ])
    lines.append("</svg>")
    (ROOT / "images" / output_name).write_text("\n".join(lines) + "\n", encoding="utf-8")


if __name__ == "__main__":
    for name, entries in GALLERIES.items():
        build_gallery(name, entries)
        print(f"Đã tạo images/{name}")
