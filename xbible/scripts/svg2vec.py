import struct
import xml.etree.ElementTree as ET
import os
import re

def parse_color(hex_str):
    if not hex_str or hex_str == "none": return None
    hex_str = hex_str.lstrip("#")
    if len(hex_str) == 3: hex_str = "".join([c*2 for c in hex_str])
    return int(hex_str, 16)

def svg_to_vec(svg_path, out_path):
    try:
        tree = ET.parse(svg_path)
        root = tree.getroot()

        viewbox_str = root.attrib.get("viewBox", "0 0 24 24")
        vb = [float(x) for x in viewbox_str.replace(",", " ").split()]
        vx, vy, vw, vh = vb

        def nx(val): return max(0, min(255, int(((float(val) - vx) / vw) * 255)))
        def ny(val): return max(0, min(255, int(((float(val) - vy) / vh) * 255)))

        with open(out_path, "wb") as f:
            for elem in root.iter():
                tag = elem.tag.split("}")[-1]

                fill = parse_color(elem.attrib.get("fill", "#FFFFFF"))
                if fill is not None:
                    f.write(struct.pack(">BI", 1, fill)) # Op 1: SetColor

                if tag == "rect":
                    x = nx(elem.attrib.get("x", 0))
                    y = ny(elem.attrib.get("y", 0))
                    w = nx(float(elem.attrib.get("width", 0)) + vx)
                    h = ny(float(elem.attrib.get("height", 0)) + vy)
                    f.write(struct.pack(">BBBBB", 2, x, y, w, h)) # Op 2: FillRect

                elif tag == "circle":
                    cx = nx(elem.attrib.get("cx", 0))
                    cy = ny(elem.attrib.get("cy", 0))
                    r = nx(float(elem.attrib.get("r", 0)) + vx)
                    f.write(struct.pack(">BBBB", 3, cx, cy, r)) # Op 3: FillCircle

                elif tag == "line":
                    x1, y1 = nx(elem.attrib.get("x1", 0)), ny(elem.attrib.get("y1", 0))
                    x2, y2 = nx(elem.attrib.get("x2", 0)), ny(elem.attrib.get("y2", 0))
                    w = max(1, nx(float(elem.attrib.get("stroke-width", 2))))
                    f.write(struct.pack(">BBBBBB", 5, x1, y1, x2, y2, w)) # Op 5: ThickLine

                elif tag == "polygon":
                    pts_str = elem.attrib.get("points", "").replace(",", " ")
                    pts = [float(p) for p in pts_str.split()]
                    coords = [(nx(pts[i]), ny(pts[i+1])) for i in range(0, len(pts), 2)]
                    for i in range(1, len(coords) - 1):
                        f.write(struct.pack(">BBBBBBB", 4,
                            coords[0][0], coords[0][1],
                            coords[i][0], coords[i][1],
                            coords[i+1][0], coords[i+1][1])) # Op 4: FillTriangle

        print(f"Converted: {svg_path} -> {out_path} ({os.path.getsize(out_path)} bytes)")
    except Exception as e:
        print(f"Error converting {svg_path}: {e}")

if not os.path.exists("resources/icons"):
    os.makedirs("resources/icons")

input_dir = "data/icons"
for filename in os.listdir(input_dir):
    if filename.endswith(".svg"):
        svg_path = os.path.join(input_dir, filename)
        out_filename = filename.replace(".svg", ".vec")
        out_path = os.path.join("resources/icons", out_filename)
        svg_to_vec(svg_path, out_path)
